package net.berkeley.peterseibel;

import static java.lang.Long.parseLong;
import static java.lang.Math.*;
import static java.util.stream.Collectors.*;
import static java.util.stream.Gatherers.*;

import module java.base;

public class Day05_RhythmicFactory extends Solution<String, Long> {

  private static final Pattern APPEND = Pattern.compile("^(\\d+)$");
  private static final Pattern MULTIPLY = Pattern.compile("^\\*(\\d+)$");
  private static final Pattern DIVIDE = Pattern.compile("^/(\\d+)$");
  private static final Pattern REPLACE = Pattern.compile("^(\\d+)->(\\d+)$");
  private static final Pattern OCTAL = Pattern.compile("^oct$");
  private static final Pattern BACKSPACE = Pattern.compile("^bksp$");

  private LongUnaryOperator compileButton(String command) {
    Matcher m = APPEND.matcher(command);
    if (m.matches()) {
      long arg = parseLong(m.group(1));
      return n -> n * 10 + arg;
    }

    m = MULTIPLY.matcher(command);
    if (m.matches()) {
      long arg = parseLong(m.group(1));
      return n -> n * arg;
    }

    m = DIVIDE.matcher(command);
    if (m.matches()) {
      long arg = parseLong(m.group(1));
      return n -> n / arg;
    }

    m = REPLACE.matcher(command);
    if (m.matches()) {
      String from = m.group(1);
      String to = m.group(2);
      return n -> parseLong((n + "").replace(from, to));
    }

    m = OCTAL.matcher(command);
    if (m.matches()) {
      return n -> parseLong("%o".formatted(n));
    }

    m = BACKSPACE.matcher(command);
    if (m.matches()) {
      return n -> n / 10;
    }
    throw new Error("wat! couldn't parse command %s".formatted(command));

  }

  public Day05_RhythmicFactory() {
    super(5, Data::asString, Data::asLong);
  }

  public Long part1(String text) {
    List<LongUnaryOperator> buttons = buttons(text);

    Set<Long> nums = new HashSet<>(Set.of(0L));

    Set<Long> current = nums;
    for (int i = 0; i < 3; i++) {
      current = nextNumbers(current, buttons).collect(toSet());
      nums.addAll(current);
    }

    return nums.stream().mapToLong(n -> n).sum();
  }

  public Long part2(String text) {
    List<LongUnaryOperator> buttons = buttons(text);
    Set<Long> nums = new HashSet<>(Set.of(0L));

    while (nums.addAll(newNumbersLimited(nums, buttons)))
      ;

    return nums.stream().mapToLong(n -> n).sum();
  }

  private Stream<Long> nextNumbers(Set<Long> nums, List<LongUnaryOperator> buttons) {
    return nums.stream().flatMap(n -> buttons.stream().map(b -> b.applyAsLong(n)));
  }

  private Set<Long> newNumbersLimited(Set<Long> nums, List<LongUnaryOperator> buttons) {
    Set<Long> nexts = nextNumbers(nums, buttons).filter(m -> m <= 9999).collect(toCollection(HashSet::new));
    nexts.removeAll(nums);
    return nexts;
  }

  private List<LongUnaryOperator> buttons(String text) {
    return Pattern.compile("\\[(.*?)\\]").matcher(text).results().map(r -> r.group(1)).map(this::compileButton).toList();
  }
}
