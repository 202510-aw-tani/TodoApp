package com.example.todo.controller;

import com.example.todo.entity.Todo;
import com.example.todo.entity.TodoPriority;
import com.example.todo.form.TodoForm;
import com.example.todo.security.CustomUserPrincipal;
import com.example.todo.service.CategoryService;
import com.example.todo.service.AssigneeService;
import com.example.todo.service.FileStorageService;
import com.example.todo.service.TodoAttachmentService;
import com.example.todo.service.TodoService;
import com.example.todo.urgency.UrgencyEvaluator;
import com.example.todo.urgency.UrgencyResult;
import com.example.todo.calendar.CalendarCell;
import com.example.todo.calendar.CalendarColor;
import com.example.todo.entity.RepeatType;
import com.example.todo.repeat.RepeatCalculator;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.context.MessageSource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.context.i18n.LocaleContextHolder;

@Controller
@RequestMapping
public class TodoController {
  private final TodoService todoService;
  private final CategoryService categoryService;
  private final AssigneeService assigneeService;
  private final TodoAttachmentService todoAttachmentService;
  private final FileStorageService fileStorageService;
  private final MessageSource messageSource;
  private final UrgencyEvaluator urgencyEvaluator;

  public TodoController(
      TodoService todoService,
      CategoryService categoryService,
      AssigneeService assigneeService,
      TodoAttachmentService todoAttachmentService,
      FileStorageService fileStorageService,
      MessageSource messageSource,
      UrgencyEvaluator urgencyEvaluator) {
    this.todoService = todoService;
    this.categoryService = categoryService;
    this.assigneeService = assigneeService;
    this.todoAttachmentService = todoAttachmentService;
    this.fileStorageService = fileStorageService;
    this.messageSource = messageSource;
    this.urgencyEvaluator = urgencyEvaluator;
  }

  @GetMapping("/")
  public String root() {
    return "redirect:/todos";
  }

  @GetMapping("/todos")
  public String list(
      @RequestParam(name = "keyword", required = false) String keyword,
      @RequestParam(name = "creator", required = false) String creator,
      @RequestParam(name = "categoryId", required = false) Long categoryId,
      @RequestParam(name = "sort", required = false, defaultValue = "createdAt") String sort,
      @RequestParam(name = "direction", required = false, defaultValue = "desc") String direction,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "view", required = false, defaultValue = "list") String view,
      @RequestParam(name = "ym", required = false) String ym,
      @RequestParam(name = "weekStart", required = false) String weekStart,
      @AuthenticationPrincipal CustomUserPrincipal principal,
      Authentication authentication,
      Model model) {
    String resolvedView = resolveView(view);
    Long scopeUserId = resolveScopeUserId(principal, authentication);
    Page<Todo> todoPage = todoService.findTodosPaged(
        scopeUserId, keyword, creator, categoryId, sort, direction, page, 10);
    List<Todo> todos = todoPage.getContent();
    Map<Long, String> urgencyTokens = new HashMap<>();
    Map<Long, String> urgencyLabels = new HashMap<>();
    Map<Long, Long> urgencyRemainingSeconds = new HashMap<>();
    for (Todo todo : todos) {
      String dueDate = todo.getDeadline() == null ? null : todo.getDeadline().toString();
      UrgencyResult result = urgencyEvaluator.evaluate(dueDate);
      String token = result.getToken();
      if (todo.isCompleted()) {
        token = token + " muted";
      }
      urgencyTokens.put(todo.getId(), token);
      urgencyLabels.put(todo.getId(), result.getLabel());
      urgencyRemainingSeconds.put(todo.getId(), result.getRemainingSeconds());
    }
    model.addAttribute("todos", todos);
    model.addAttribute("page", todoPage);
    model.addAttribute("urgencyTokens", urgencyTokens);
    model.addAttribute("urgencyLabels", urgencyLabels);
    model.addAttribute("urgencyRemainingSeconds", urgencyRemainingSeconds);
    model.addAttribute("resultCount", todoPage.getTotalElements());
    model.addAttribute("pageSize", todoPage.getSize());
    model.addAttribute("pageNumber", todoPage.getNumber() + 1);
    long total = todoPage.getTotalElements();
    long start = total == 0 ? 0 : (long) (todoPage.getNumber() * todoPage.getSize()) + 1;
    long end = total == 0 ? 0 : start + todos.size() - 1;
    model.addAttribute("rangeStart", start);
    model.addAttribute("rangeEnd", end);
    LocalDate today = LocalDate.now();
    model.addAttribute("today", today);
    model.addAttribute("warningDate", today.plusDays(3));
    model.addAttribute("keyword", keyword);
    model.addAttribute("creator", creator);
    model.addAttribute("categoryId", categoryId);
    model.addAttribute("sort", sort);
    model.addAttribute("direction", direction);
    model.addAttribute("categories", categoryService.findAll());
    model.addAttribute("view", resolvedView);
    attachMonthWeekModel(model, resolvedView, ym, weekStart, today);
    return "index";
  }

  @GetMapping("/todos/new")
  public String createForm(Model model) {
    TodoForm form = new TodoForm();
    form.setPriority(TodoPriority.LOW.name());
    form.setRepeatType(RepeatType.NONE.name());
    form.setRepeatInterval(1);
    model.addAttribute("todoForm", form);
    model.addAttribute("isEdit", false);
    model.addAttribute("priorities", TodoPriority.values());
    model.addAttribute("categories", categoryService.findAll());
    model.addAttribute("assignees", assigneeService.findAll());
    addCalendarColors(model);
    addRepeatTypes(model);
    return "create";
  }

  @PostMapping("/todos/confirm")
  public String confirm(
      @Valid @ModelAttribute("todoForm") TodoForm todoForm,
      BindingResult bindingResult,
      Model model) {
    if (bindingResult.hasErrors()) {
      model.addAttribute("isEdit", todoForm.getId() != null);
      model.addAttribute("priorities", TodoPriority.values());
      model.addAttribute("categories", categoryService.findAll());
      model.addAttribute("assignees", assigneeService.findAll());
      addCalendarColors(model);
      addRepeatTypes(model);
      return "create";
    }
    model.addAttribute("isEdit", todoForm.getId() != null);
    model.addAttribute("categories", categoryService.findAll());
    model.addAttribute("assignees", assigneeService.findAll());
    addCalendarColors(model);
    addRepeatTypes(model);
    return "confirm";
  }

  @PostMapping("/todos/back")
  public String back(@ModelAttribute("todoForm") TodoForm todoForm, Model model) {
    model.addAttribute("isEdit", todoForm.getId() != null);
    model.addAttribute("priorities", TodoPriority.values());
    model.addAttribute("categories", categoryService.findAll());
    model.addAttribute("assignees", assigneeService.findAll());
    addCalendarColors(model);
    addRepeatTypes(model);
    return "create";
  }

  @PostMapping("/todos/complete")
  public String complete(
      @Valid @ModelAttribute("todoForm") TodoForm todoForm,
      BindingResult bindingResult,
      @AuthenticationPrincipal CustomUserPrincipal principal,
      Authentication authentication,
      RedirectAttributes redirectAttributes,
      Model model) {
    if (bindingResult.hasErrors()) {
      model.addAttribute("isEdit", todoForm.getId() != null);
      model.addAttribute("priorities", TodoPriority.values());
      model.addAttribute("categories", categoryService.findAll());
      model.addAttribute("assignees", assigneeService.findAll());
      addCalendarColors(model);
      addRepeatTypes(model);
      return "create";
    }
    Long userId = requireUserId(principal);
    Todo existing = null;
    if (todoForm.getId() != null) {
      existing = loadTodoForAccess(todoForm.getId(), principal, authentication);
    }
    Todo todo = toEntity(todoForm);
    todo.setUserId(existing != null ? existing.getUserId() : userId);
    Todo saved = todoService.save(todo);
    redirectAttributes.addAttribute("id", saved.getId());
    return "redirect:/todos/complete";
  }

  @GetMapping("/todos/complete")
  public String completeView(
      @RequestParam("id") Long id,
      @AuthenticationPrincipal CustomUserPrincipal principal,
      Authentication authentication,
      Model model) {
    Todo todo = loadTodoForAccess(id, principal, authentication);
    model.addAttribute("todoForm", toForm(todo));
    model.addAttribute("category", todo.getCategory());
    addCalendarColors(model);
    addRepeatTypes(model);
    return "complete";
  }

  @GetMapping("/todos/{id}")
  public String detail(
      @PathVariable("id") Long id,
      @RequestParam(name = "returnTo", required = false) String returnTo,
      @AuthenticationPrincipal CustomUserPrincipal principal,
      Authentication authentication,
      Model model) {
    Todo todo = loadTodoForAccess(id, principal, authentication);
    model.addAttribute("todo", todo);
    model.addAttribute("attachments", todoAttachmentService.findByTodoId(todo.getId()));
    model.addAttribute("returnTo", returnTo);
    addCalendarColors(model);
    model.addAttribute("repeatSummary", buildRepeatSummary(todo));
    return "detail";
  }

  @GetMapping("/todos/{id}/edit")
  public String edit(
      @PathVariable("id") Long id,
      @AuthenticationPrincipal CustomUserPrincipal principal,
      Authentication authentication,
      Model model) {
    Todo todo = loadTodoForAccess(id, principal, authentication);
    model.addAttribute("todoForm", toForm(todo));
    model.addAttribute("isEdit", true);
    model.addAttribute("priorities", TodoPriority.values());
    model.addAttribute("categories", categoryService.findAll());
    model.addAttribute("assignees", assigneeService.findAll());
    addCalendarColors(model);
    addRepeatTypes(model);
    return "create";
  }

  @GetMapping("/todos/csv")
  public ResponseEntity<byte[]> exportCsv(
      @RequestParam(name = "keyword", required = false) String keyword,
      @RequestParam(name = "creator", required = false) String creator,
      @RequestParam(name = "categoryId", required = false) Long categoryId,
      @RequestParam(name = "sort", required = false, defaultValue = "createdAt") String sort,
      @RequestParam(name = "direction", required = false, defaultValue = "desc") String direction,
      @AuthenticationPrincipal CustomUserPrincipal principal,
      Authentication authentication) {
    Long scopeUserId = resolveScopeUserId(principal, authentication);
    List<Todo> todos = todoService.findTodos(scopeUserId, keyword, creator, categoryId, sort, direction);
    DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    StringBuilder builder = new StringBuilder();
    builder.append("\uFEFF");
    builder.append("ID,タイトル,担当者,ステータス,作成日\\n");
    for (Todo todo : todos) {
      builder.append(csv(todo.getId()))
          .append(',')
          .append(csv(todo.getTitle()))
          .append(',')
          .append(csv(todo.getCreator()))
          .append(',')
          .append(csv(todo.getStatus() == null ? "" : todo.getStatus().getLabel()))
          .append(',')
          .append(csv(formatDate(todo.getCreatedAt(), dateTimeFormatter)))
          .append('\n');
    }
    String filename = "todo_" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + ".csv";
    byte[] bytes = builder.toString().getBytes(StandardCharsets.UTF_8);
    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
        .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
        .body(bytes);
  }

  @PostMapping("/todos/{id}/delete")
  public String delete(
      @PathVariable("id") Long id,
      @AuthenticationPrincipal CustomUserPrincipal principal,
      Authentication authentication) {
    Long scopeUserId = resolveScopeUserId(principal, authentication);
    if (todoService.findById(id, scopeUserId).isEmpty()) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }
    todoService.deleteById(id, scopeUserId);
    return "redirect:/todos";
  }

  @PostMapping("/todos/bulk-delete")
  public String bulkDelete(
      @RequestParam(name = "ids", required = false) List<Long> ids,
      @RequestParam(name = "keyword", required = false) String keyword,
      @RequestParam(name = "creator", required = false) String creator,
      @RequestParam(name = "categoryId", required = false) Long categoryId,
      @RequestParam(name = "sort", required = false) String sort,
      @RequestParam(name = "direction", required = false) String direction,
      @RequestParam(name = "page", required = false) Integer page,
      @RequestParam(name = "view", required = false) String view,
      @AuthenticationPrincipal CustomUserPrincipal principal,
      Authentication authentication) {
    Long scopeUserId = resolveScopeUserId(principal, authentication);
    if (scopeUserId != null && ids != null) {
      for (Long id : ids) {
        if (todoService.findById(id, scopeUserId).isEmpty()) {
          throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
      }
    }
    todoService.deleteByIds(ids, scopeUserId);
    String redirect = "redirect:/todos";
    String query = buildQuery(keyword, creator, categoryId, sort, direction, page, view);
    return query.isEmpty() ? redirect : redirect + "?" + query;
  }

  @PostMapping("/todos/{id}/status")
  public String cycleStatus(
      @PathVariable("id") Long id,
      @RequestParam(name = "keyword", required = false) String keyword,
      @RequestParam(name = "creator", required = false) String creator,
      @RequestParam(name = "categoryId", required = false) Long categoryId,
      @RequestParam(name = "sort", required = false) String sort,
      @RequestParam(name = "direction", required = false) String direction,
      @RequestParam(name = "page", required = false) Integer page,
      @RequestParam(name = "view", required = false) String view,
      @AuthenticationPrincipal CustomUserPrincipal principal,
      Authentication authentication) {
    Long scopeUserId = resolveScopeUserId(principal, authentication);
    if (todoService.findById(id, scopeUserId).isEmpty()) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }
    todoService.cycleStatus(id, scopeUserId);
    String redirect = "redirect:/todos";
    String query = buildQuery(keyword, creator, categoryId, sort, direction, page, view);
    return query.isEmpty() ? redirect : redirect + "?" + query;
  }

  @PostMapping("/todos/{id}/attachments")
  public String uploadAttachment(
      @PathVariable("id") Long id,
      @RequestParam("file") MultipartFile file,
      @AuthenticationPrincipal CustomUserPrincipal principal,
      Authentication authentication,
      RedirectAttributes redirectAttributes) {
    Todo todo = loadTodoForAccess(id, principal, authentication);
    if (file == null || file.isEmpty()) {
      String message = messageSource.getMessage(
          "todo.attachments.select",
          null,
          LocaleContextHolder.getLocale());
      redirectAttributes.addFlashAttribute("attachmentError", message);
      redirectAttributes.addAttribute("id", todo.getId());
      return "redirect:/todos/{id}";
    }
    todoAttachmentService.addAttachment(todo.getId(), file);
    redirectAttributes.addAttribute("id", todo.getId());
    return "redirect:/todos/{id}";
  }

  @GetMapping("/todos/{todoId}/attachments/{attachmentId}")
  public ResponseEntity<Resource> downloadAttachment(
      @PathVariable("todoId") Long todoId,
      @PathVariable("attachmentId") Long attachmentId,
      @AuthenticationPrincipal CustomUserPrincipal principal,
      Authentication authentication) {
    Todo todo = loadTodoForAccess(todoId, principal, authentication);
    var attachment = todoAttachmentService.findById(attachmentId);
    if (attachment == null || !attachment.getTodoId().equals(todo.getId())) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
    Resource resource = fileStorageService.loadAsResource(attachment.getStoredFilename());
    String safeFilename = fileStorageService.sanitizeFilename(attachment.getOriginalFilename());
    return ResponseEntity.ok()
        .contentType(MediaType.APPLICATION_OCTET_STREAM)
        .header(HttpHeaders.CONTENT_DISPOSITION,
            "attachment; filename=\"" + UriUtils.encode(safeFilename, StandardCharsets.UTF_8) + "\"")
        .body(resource);
  }

  @PostMapping("/todos/{todoId}/attachments/{attachmentId}/delete")
  public String deleteAttachment(
      @PathVariable("todoId") Long todoId,
      @PathVariable("attachmentId") Long attachmentId,
      @AuthenticationPrincipal CustomUserPrincipal principal,
      Authentication authentication,
      RedirectAttributes redirectAttributes) {
    Todo todo = loadTodoForAccess(todoId, principal, authentication);
    var attachment = todoAttachmentService.findById(attachmentId);
    if (attachment == null || !attachment.getTodoId().equals(todo.getId())) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
    todoAttachmentService.deleteAttachment(attachmentId);
    redirectAttributes.addAttribute("id", todo.getId());
    return "redirect:/todos/{id}";
  }

  @PostMapping("/todos/{id}/priority")
  public String cyclePriority(
      @PathVariable("id") Long id,
      @RequestParam(name = "keyword", required = false) String keyword,
      @RequestParam(name = "creator", required = false) String creator,
      @RequestParam(name = "categoryId", required = false) Long categoryId,
      @RequestParam(name = "sort", required = false) String sort,
      @RequestParam(name = "direction", required = false) String direction,
      @RequestParam(name = "page", required = false) Integer page,
      @RequestParam(name = "view", required = false) String view,
      @AuthenticationPrincipal CustomUserPrincipal principal,
      Authentication authentication) {
    Long scopeUserId = resolveScopeUserId(principal, authentication);
    if (todoService.findById(id, scopeUserId).isEmpty()) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }
    todoService.cyclePriority(id, scopeUserId);
    String redirect = "redirect:/todos";
    String query = buildQuery(keyword, creator, categoryId, sort, direction, page, view);
    return query.isEmpty() ? redirect : redirect + "?" + query;
  }

  private Long resolveScopeUserId(CustomUserPrincipal principal, Authentication authentication) {
    if (isAdmin(authentication)) {
      return null;
    }
    return requireUserId(principal);
  }

  private boolean isAdmin(Authentication authentication) {
    if (authentication == null) {
      return false;
    }
    return authentication.getAuthorities().stream()
        .anyMatch(auth -> "ROLE_ADMIN".equals(auth.getAuthority()));
  }

  private Long requireUserId(CustomUserPrincipal principal) {
    if (principal == null || principal.getId() == null) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
    }
    return principal.getId();
  }

  private Todo loadTodoForAccess(
      Long id,
      CustomUserPrincipal principal,
      Authentication authentication) {
    Long scopeUserId = resolveScopeUserId(principal, authentication);
    return todoService.findById(id, scopeUserId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
  }

  private String buildQuery(
      String keyword,
      String creator,
      Long categoryId,
      String sort,
      String direction,
      Integer page,
      String view) {
    StringBuilder builder = new StringBuilder();
    if (keyword != null && !keyword.isBlank()) {
      appendQuery(builder, "keyword", UriUtils.encodeQueryParam(keyword, StandardCharsets.UTF_8));
    }
    if (creator != null && !creator.isBlank()) {
      appendQuery(builder, "creator", UriUtils.encodeQueryParam(creator, StandardCharsets.UTF_8));
    }
    if (categoryId != null) {
      appendQuery(builder, "categoryId", String.valueOf(categoryId));
    }
    if (sort != null && !sort.isBlank()) {
      appendQuery(builder, "sort", UriUtils.encodeQueryParam(sort, StandardCharsets.UTF_8));
    }
    if (direction != null && !direction.isBlank()) {
      appendQuery(builder, "direction", UriUtils.encodeQueryParam(direction, StandardCharsets.UTF_8));
    }
    if (page != null) {
      appendQuery(builder, "page", String.valueOf(page));
    }
    if (view != null && !view.isBlank()) {
      appendQuery(builder, "view", UriUtils.encodeQueryParam(view, StandardCharsets.UTF_8));
    }
    return builder.toString();
  }

  private String resolveView(String view) {
    if ("month".equalsIgnoreCase(view)) {
      return "month";
    }
    if ("week".equalsIgnoreCase(view)) {
      return "week";
    }
    return "list";
  }

  private void attachMonthWeekModel(
      Model model,
      String view,
      String ym,
      String weekStart,
      LocalDate today) {
    YearMonth target = parseYearMonthOrDefault(ym, YearMonth.from(today));
    model.addAttribute("year", target.getYear());
    model.addAttribute("month", target.getMonthValue());
    model.addAttribute("monthMatrix", buildMonthMatrix(target, today));

    LocalDate start = parseDateOrDefault(weekStart, today);
    LocalDate weekStartDate = toSunday(start);
    model.addAttribute("weekStartDate", weekStartDate);
    model.addAttribute("weekEndDate", weekStartDate.plusDays(6));
    model.addAttribute("weekDays", buildWeekDays(weekStartDate, today));
  }

  private YearMonth parseYearMonthOrDefault(String ym, YearMonth fallback) {
    if (ym == null || ym.isBlank()) {
      return fallback;
    }
    try {
      return YearMonth.parse(ym.trim());
    } catch (DateTimeParseException ex) {
      return fallback;
    }
  }

  private LocalDate parseDateOrDefault(String value, LocalDate fallback) {
    if (value == null || value.isBlank()) {
      return fallback;
    }
    try {
      return LocalDate.parse(value.trim());
    } catch (DateTimeParseException ex) {
      return fallback;
    }
  }

  private LocalDate toSunday(LocalDate date) {
    int diff = date.getDayOfWeek().getValue() % 7;
    return date.minusDays(diff);
  }

  private List<List<CalendarCell>> buildMonthMatrix(YearMonth month, LocalDate today) {
    LocalDate first = month.atDay(1);
    LocalDate start = toSunday(first);
    LocalDate end = toSunday(month.atEndOfMonth()).plusDays(6);
    List<List<CalendarCell>> weeks = new java.util.ArrayList<>();
    LocalDate cursor = start;
    while (!cursor.isAfter(end)) {
      List<CalendarCell> week = new java.util.ArrayList<>(7);
      for (int i = 0; i < 7; i++) {
        boolean outside = cursor.getMonthValue() != month.getMonthValue();
        boolean isToday = cursor.equals(today);
        week.add(new CalendarCell(cursor, String.valueOf(cursor.getDayOfMonth()), outside, isToday));
        cursor = cursor.plusDays(1);
      }
      weeks.add(week);
    }
    return weeks;
  }

  private List<CalendarCell> buildWeekDays(LocalDate weekStartDate, LocalDate today) {
    List<CalendarCell> days = new java.util.ArrayList<>(7);
    for (int i = 0; i < 7; i++) {
      LocalDate date = weekStartDate.plusDays(i);
      boolean isToday = date.equals(today);
      days.add(new CalendarCell(date, date.format(DateTimeFormatter.ofPattern("MM-dd")), false, isToday));
    }
    return days;
  }

  private void appendQuery(StringBuilder builder, String key, String value) {
    if (builder.length() > 0) {
      builder.append("&");
    }
    builder.append(key).append("=").append(value);
  }

  private String formatDate(LocalDateTime dateTime, DateTimeFormatter formatter) {
    if (dateTime == null) {
      return "";
    }
    return formatter.format(dateTime);
  }

  private String csv(Object value) {
    if (value == null) {
      return "";
    }
    String text = String.valueOf(value);
    String escaped = text.replace("\"", "\"\"");
    if (escaped.contains(",") || escaped.contains("\n") || escaped.contains("\r")) {
      return "\"" + escaped + "\"";
    }
    return escaped;
  }

  private TodoForm toForm(Todo todo) {
    TodoForm form = new TodoForm();
    form.setId(todo.getId());
    form.setAuthor(todo.getCreator());
    form.setTitle(todo.getTitle());
    form.setDetail(todo.getDetail());
    form.setPriority(todo.getPriority() == null ? null : todo.getPriority().name());
    form.setCategoryId(todo.getCategoryId());
    form.setCalendarColor(todo.getCalendarColor());
    form.setRepeatType(todo.getRepeatType() == null ? RepeatType.NONE.name() : todo.getRepeatType().name());
    form.setRepeatInterval(todo.getRepeatInterval());
    form.setRepeatDaysOfWeek(splitDays(todo.getRepeatDaysOfWeek()));
    form.setRepeatEndDate(todo.getRepeatEndDate());
    form.setDeadline(todo.getDeadline());
    return form;
  }

  private Todo toEntity(TodoForm form) {
    Todo todo = new Todo();
    todo.setId(form.getId());
    todo.setCreator(form.getAuthor());
    todo.setTitle(form.getTitle());
    todo.setDetail(form.getDetail());
    todo.setPriority(TodoPriority.from(form.getPriority()));
    todo.setCategoryId(form.getCategoryId());
    todo.setCalendarColor(form.getCalendarColor());
    todo.setRepeatType(parseRepeatType(form.getRepeatType()));
    todo.setRepeatInterval(form.getRepeatInterval());
    todo.setRepeatDaysOfWeek(joinDays(form.getRepeatDaysOfWeek()));
    todo.setRepeatEndDate(form.getRepeatEndDate());
    todo.setDeadline(form.getDeadline());
    return todo;
  }

  private void addCalendarColors(Model model) {
    model.addAttribute("calendarColors", CalendarColor.values());
  }

  private void addRepeatTypes(Model model) {
    model.addAttribute("repeatTypes", RepeatType.values());
  }

  private RepeatType parseRepeatType(String value) {
    if (value == null || value.isBlank()) {
      return RepeatType.NONE;
    }
    try {
      return RepeatType.valueOf(value);
    } catch (IllegalArgumentException ex) {
      return RepeatType.NONE;
    }
  }

  private java.util.List<String> splitDays(String csv) {
    if (csv == null || csv.isBlank()) {
      return java.util.List.of();
    }
    return java.util.Arrays.stream(csv.split(","))
        .map(String::trim)
        .filter(s -> !s.isBlank())
        .toList();
  }

  private String joinDays(java.util.List<String> days) {
    if (days == null || days.isEmpty()) {
      return null;
    }
    java.util.Set<java.time.DayOfWeek> set = new java.util.LinkedHashSet<>();
    for (String day : days) {
      if (day == null || day.isBlank()) {
        continue;
      }
      set.add(java.time.DayOfWeek.valueOf(day));
    }
    String result = RepeatCalculator.formatDays(set);
    return result.isBlank() ? null : result;
  }

  private String buildRepeatSummary(Todo todo) {
    if (todo.getRepeatType() == null || todo.getRepeatType() == RepeatType.NONE) {
      return "";
    }
    StringBuilder builder = new StringBuilder();
    builder.append(todo.getRepeatType().name());
    Integer interval = todo.getRepeatInterval();
    if (interval != null && interval > 1) {
      builder.append(" x").append(interval);
    }
    if (todo.getRepeatType() == RepeatType.WEEKLY) {
      var days = RepeatCalculator.parseDays(todo.getRepeatDaysOfWeek());
      if (!days.isEmpty()) {
        builder.append(" (");
        boolean first = true;
        for (java.time.DayOfWeek day : days) {
          if (!first) builder.append(',');
          builder.append(day.name().substring(0, 3));
          first = false;
        }
        builder.append(")");
      }
    }
    if (todo.getRepeatEndDate() != null) {
      builder.append(" until ").append(todo.getRepeatEndDate());
    }
    return builder.toString();
  }
}
