package net.berkeley.peterseibel;

import static java.lang.Long.parseLong;
import static java.lang.Math.*;
import static java.util.Collections.*;
import static java.util.stream.Collectors.*;
import static java.util.stream.Gatherers.*;

import module java.base;

public class Day05_RhythmicFactory extends Solution<String, Long> {

  private enum ButtonPattern {
    APPEND("(\\d+)"),
    MULTIPLY("\\*(\\d+)"),
    DIVIDE("/(\\d+)"),
    REPLACE("(\\d+)->(\\d+)"),
    OCTAL("oct"),
    BACKSPACE("bksp");

    private Pattern pattern;

    private ButtonPattern(String pattern) {
      this.pattern = Pattern.compile("^%s$".formatted(pattern));
    }

    public static Button compileOne(String command) {
      return Arrays.stream(values())
          .map(p -> new ButtonMatch(p, p.pattern.matcher(command)))
          .filter(m -> m.matcher().matches())
          .findFirst()
          .map(ButtonPattern::toButton)
          .get();
    }

    private static Button toButton(ButtonMatch m) {
      return switch (m.pattern()) {
        case APPEND -> {
          long arg = parseLong(m.matcher().group(1));
          yield new Button(n -> n * 10 + arg);
        }
        case MULTIPLY -> {
          long arg = parseLong(m.matcher().group(1));
          yield new Button(n -> n * arg);
        }
        case DIVIDE -> {
          long arg = parseLong(m.matcher().group(1));
          yield new Button(n -> n / arg);
        }
        case REPLACE -> {
          String from = m.matcher().group(1);
          String to = m.matcher().group(2);
          yield new Button(n -> parseLong((n + "").replace(from, to)));
        }
        case OCTAL -> new Button(n -> parseLong("%o".formatted(n)));
        case BACKSPACE -> new Button(n -> n / 10);
      };
    }

  }

  private record ButtonMatch(ButtonPattern pattern, Matcher matcher) {}

  private record Button(LongUnaryOperator op) {

    public long press(long current) {
      return op.applyAsLong(current);
    }

    public static List<Button> compile(String text) {
      return Pattern.compile("\\[(.*?)\\]")
          .matcher(text)
          .results()
          .map(r -> r.group(1))
          .map(ButtonPattern::compileOne)
          .toList();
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
