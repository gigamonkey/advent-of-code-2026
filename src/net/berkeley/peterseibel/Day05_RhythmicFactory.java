package net.berkeley.peterseibel;

import static java.lang.Long.parseLong;
import static java.lang.Math.*;
import static java.util.Collections.*;
import static java.util.stream.Collectors.*;
import static java.util.stream.Gatherers.*;

import module java.base;

public class Day05_RhythmicFactory extends Solution<String, Long> {

  private record Button(LongUnaryOperator op) {
    public long press(long current) {
      return op.applyAsLong(current);
    }
  }

  private enum ButtonSpec {
    APPEND("(\\d+)") {
      public Button toButton(Matcher m) {
        long arg = parseLong(m.group(1));
        return new Button(n -> n * 10 + arg);
      }
    },

    MULTIPLY("\\*(\\d+)") {
      public Button toButton(Matcher m) {
        long arg = parseLong(m.group(1));
        return new Button(n -> n * arg);
      }
    },

    DIVIDE("/(\\d+)") {
      public Button toButton(Matcher m) {
        long arg = parseLong(m.group(1));
        return new Button(n -> n / arg);
      }
    },

    REPLACE("(\\d+)->(\\d+)") {
      public Button toButton(Matcher m) {
        String from = m.group(1);
        String to = m.group(2);
        return new Button(n -> parseLong((n + "").replace(from, to)));
      }
    },

    OCTAL("oct") {
      public Button toButton(Matcher m) {
        return new Button(n -> parseLong("%o".formatted(n)));
      }
    },

    BACKSPACE("bksp") {
      public Button toButton(Matcher m) {
        return new Button(n -> n / 10);
      }
    };

    private Pattern pattern;

    private ButtonSpec(String pattern) {
      this.pattern = Pattern.compile("^%s$".formatted(pattern));
    }

    public abstract Button toButton(Matcher m);

    private static Button compileCommand(String command) {
      record SpecMatcher(ButtonSpec spec, Matcher matcher) {}

      return Arrays.stream(values())
          .map(spec -> new SpecMatcher(spec, spec.pattern.matcher(command)))
          .filter(sm -> sm.matcher().matches())
          .findFirst()
          .map(sm -> sm.spec().toButton(sm.matcher()))
          .get();
    }
  }

  public Day05_RhythmicFactory() {
    super(5, Data::asString, Data::asLong);
  }

  public Long part1(String text) {
    List<Button> buttons = compile(text);
    Set<Long> nums = new HashSet<>(Set.of(0L));

    Set<Long> current = unmodifiableSet(nums);
    for (int i = 0; i < 3; i++) {
      current = nextNumbers(current, buttons).collect(toSet());
      nums.addAll(current);
    }

    return total(nums);
  }

  public Long part2(String text) {
    List<Button> buttons = compile(text);
    Set<Long> nums = new HashSet<>(Set.of(0L));

    while (nums.addAll(newNumbersLimited(nums, buttons)))
      ;

    return total(nums);
  }

  public static List<Button> compile(String text) {
    return Pattern.compile("\\[(.*?)\\]")
        .matcher(text)
        .results()
        .map(r -> r.group(1))
        .map(ButtonSpec::compileCommand)
        .toList();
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
