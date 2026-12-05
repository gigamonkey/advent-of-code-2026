package net.berkeley.peterseibel;

import static java.lang.Long.parseLong;
import static java.lang.Math.*;
import static java.util.Collections.*;
import static java.util.stream.Collectors.*;
import static java.util.stream.Gatherers.*;

import module java.base;

public class Day05_RhythmicFactory extends Solution<String, Long> {

  private record Button(LongUnaryOperator op) {

    private static final Pattern APPEND = Pattern.compile("^(\\d+)$");
    private static final Pattern MULTIPLY = Pattern.compile("^\\*(\\d+)$");
    private static final Pattern DIVIDE = Pattern.compile("^/(\\d+)$");
    private static final Pattern REPLACE = Pattern.compile("^(\\d+)->(\\d+)$");
    private static final Pattern OCTAL = Pattern.compile("^oct$");
    private static final Pattern BACKSPACE = Pattern.compile("^bksp$");

    public long press(long current) {
      return op.applyAsLong(current);
    }

    public static List<Button> compile(String text) {
      return Pattern.compile("\\[(.*?)\\]").matcher(text).results().map(r -> compileOne(r.group(1))).toList();
    }

    private static Button compileOne(String command) {
      Matcher m = APPEND.matcher(command);
      if (m.matches()) {
        long arg = parseLong(m.group(1));
        return new Button(n -> n * 10 + arg);
      }

      m = MULTIPLY.matcher(command);
      if (m.matches()) {
        long arg = parseLong(m.group(1));
        return new Button(n -> n * arg);
      }

      m = DIVIDE.matcher(command);
      if (m.matches()) {
        long arg = parseLong(m.group(1));
        return new Button(n -> n / arg);
      }

      m = REPLACE.matcher(command);
      if (m.matches()) {
        String from = m.group(1);
        String to = m.group(2);
        return new Button(n -> parseLong((n + "").replace(from, to)));
      }

      m = OCTAL.matcher(command);
      if (m.matches()) {
        return new Button(n -> parseLong("%o".formatted(n)));
      }

      m = BACKSPACE.matcher(command);
      if (m.matches()) {
        return new Button(n -> n / 10);
      }
      throw new Error("wat! couldn't parse command %s".formatted(command));
    }
  }

  public Day05_RhythmicFactory() {
    super(5, Data::asString, Data::asLong);
  }

  public Long part1(String text) {
    List<Button> buttons = Button.compile(text);
    Set<Long> nums = new HashSet<>(Set.of(0L));

    Set<Long> current = unmodifiableSet(nums);
    for (int i = 0; i < 3; i++) {
      current = nextNumbers(current, buttons).collect(toSet());
      nums.addAll(current);
    }

    return total(nums);
  }

  public Long part2(String text) {
    List<Button> buttons = Button.compile(text);
    Set<Long> nums = new HashSet<>(Set.of(0L));

    while (nums.addAll(newNumbersLimited(nums, buttons)))
      ;

    return total(nums);
  }

  private long total(Set<Long> nums) {
    return nums.stream().mapToLong(n -> n).sum();
  }

  private Stream<Long> nextNumbers(Set<Long> nums, List<Button> buttons) {
    return nums.stream().flatMap(n -> buttons.stream().map(b -> b.press(n)));
  }

  private Set<Long> newNumbersLimited(Set<Long> nums, List<Button> buttons) {
    return nextNumbers(nums, buttons).filter(m -> m <= 9999).collect(toCollection(HashSet::new));
  }
}
