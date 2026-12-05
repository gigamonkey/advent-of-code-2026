package net.berkeley.peterseibel;

import static java.lang.Long.parseLong;
import static java.lang.Math.*;
import static java.util.stream.Collectors.*;
import static java.util.stream.Gatherers.*;

import module java.base;

public class Day05_RhythmicFactory extends Solution<String, Long> {

  private record Button(String command) {

    private static final Pattern APPEND = Pattern.compile("^(\\d+)$");
    private static final Pattern MULTIPLY = Pattern.compile("^\\*(\\d+)$");
    private static final Pattern DIVIDE = Pattern.compile("^/(\\d+)$");
    private static final Pattern REPLACE = Pattern.compile("^(\\d+)->(\\d+)$");
    private static final Pattern OCTAL = Pattern.compile("^oct$");
    private static final Pattern BACKSPACE = Pattern.compile("^bksp$");

    public long eval(long current) {
      Matcher m = APPEND.matcher(command);
      if (m.matches()) {
        return current * 10 + parseLong(m.group(1));
      }

      m = MULTIPLY.matcher(command);
      if (m.matches()) {
        return current * parseLong(m.group(1));
      }

      m = DIVIDE.matcher(command);
      if (m.matches()) {
        return current / parseLong(m.group(1));
      }

      m = REPLACE.matcher(command);
      if (m.matches()) {
        return parseLong((current + "").replace(m.group(1), m.group(2)));
      }

      m = OCTAL.matcher(command);
      if (m.matches()) {
        return parseLong("%o".formatted(current));
      }

      m = BACKSPACE.matcher(command);
      if (m.matches()) {
        return current / 10;
      }

      throw new Error("wat! can't parse %s".formatted(command));
    }
  }

  public Day05_RhythmicFactory() {
    super(5, Data::asString, Data::asLong);
  }

  public Long part1(String text) {
    List<Button> buttons = buttons(text);

    Set<Long> nums = new HashSet<>(Set.of(0L));

    Set<Long> current = nums;
    for (int i = 0; i < 3; i++) {
      current = nextNumbers(current, buttons).collect(toSet());
      nums.addAll(current);
    }

    return nums.stream().mapToLong(n -> n).sum();
  }

  public Long part2(String text) {
    List<Button> buttons = buttons(text);
    Set<Long> nums = new HashSet<>(Set.of(0L));

    while (nums.addAll(newNumbersLimited(nums, buttons)))
      ;

    return nums.stream().mapToLong(n -> n).sum();
  }

  private Stream<Long> nextNumbers(Set<Long> nums, List<Button> buttons) {
    return nums.stream().flatMap(n -> buttons.stream().map(b -> b.eval(n)));
  }

  private Set<Long> newNumbersLimited(Set<Long> nums, List<Button> buttons) {
    Set<Long> nexts = nextNumbers(nums, buttons).filter(m -> m <= 9999).collect(toCollection(HashSet::new));
    nexts.removeAll(nums);
    return nexts;
  }

  private static List<Button> buttons(String text) {
    return Pattern.compile("\\[(.*?)\\]").matcher(text).results().map(r -> r.group(1)).map(Button::new).toList();
  }
}
