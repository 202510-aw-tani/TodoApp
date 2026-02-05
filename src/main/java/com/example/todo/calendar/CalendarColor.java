package com.example.todo.calendar;

public enum CalendarColor {
  CYAN("CYAN", "シアン", "#00F5FF", "cal-cyan"),
  GREEN("GREEN", "グリーン", "#39FF14", "cal-green"),
  PINK("PINK", "ピンク", "#FF2D95", "cal-pink"),
  PURPLE("PURPLE", "パープル", "#B026FF", "cal-purple"),
  ORANGE("ORANGE", "オレンジ", "#FF5F1F", "cal-orange"),
  YELLOW("YELLOW", "イエロー", "#F7FF00", "cal-yellow"),
  BLUE("BLUE", "ブルー", "#1F51FF", "cal-blue");

  private final String key;
  private final String label;
  private final String hex;
  private final String cssClass;

  CalendarColor(String key, String label, String hex, String cssClass) {
    this.key = key;
    this.label = label;
    this.hex = hex;
    this.cssClass = cssClass;
  }

  public String getKey() {
    return key;
  }

  public String getLabel() {
    return label;
  }

  public String getHex() {
    return hex;
  }

  public String getCssClass() {
    return cssClass;
  }

  public static CalendarColor fromKey(String key) {
    if (key == null) {
      return null;
    }
    for (CalendarColor color : values()) {
      if (color.key.equalsIgnoreCase(key)) {
        return color;
      }
    }
    return null;
  }
}
