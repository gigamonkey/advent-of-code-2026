package net.berkeley.peterseibel;

import static java.lang.Long.parseLong;
import static java.lang.Integer.parseInt;
import static java.lang.Math.*;
import static java.util.Arrays.stream;
import static java.util.stream.Collectors.*;
import static java.util.stream.Gatherers.*;

import module java.base;

public class Day05_RhythmicFactory extends Solution<String, Long> {

  private record Button(String command) {

    private static final Pattern NUM = Pattern.compile("^(\\d+)$");
    private static final Pattern MUL = Pattern.compile("^\\*(\\d+)$");
    private static final Pattern DIV = Pattern.compile("^/(\\d+)$");
    private static final Pattern TO = Pattern.compile("^(\\d+)->(\\d+)$");
    private static final Pattern OCT = Pattern.compile("^oct$");
    private static final Pattern BKSP = Pattern.compile("^bksp$");

    public long eval(long current) {
      Matcher m = NUM.matcher(command);
      if (m.matches()) {
        return current * 10 + parseLong(m.group(1));
      }

      m = MUL.matcher(command);
      if (m.matches()) {
        return current * parseLong(m.group(1));
      }

      m = DIV.matcher(command);
      if (m.matches()) {
        return current / parseLong(m.group(1));
      }

      m = TO.matcher(command);
      if (m.matches()) {
        return parseLong((current + "").replace(m.group(1), m.group(2)));
      }

      m = OCT.matcher(command);
      if (m.matches()) {
        return parseLong("%o".formatted(current));
      }

      m = BKSP.matcher(command);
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
    List<Button> buttons = parse(text);
    // IO.println(buttons);
    // IO.println(buttons.stream().map(b -> b.eval(193)).toList());
    Set<Long> ones = buttons.stream().map(b -> b.eval(0)).collect(toSet());
    Set<Long> twos = ones.stream().flatMap(n -> buttons.stream().map(b -> b.eval(n))).collect(toSet());
    Set<Long> threes = twos.stream().flatMap(n -> buttons.stream().map(b -> b.eval(n))).collect(toSet());

    Set<Long> nums = new HashSet<>();
    nums.add(0L); // zero presses
    nums.addAll(ones);
    nums.addAll(twos);
    nums.addAll(threes);

    return nums.stream().mapToLong(n -> n).sum();
  }

  public Long part2(String text) {
    List<Button> buttons = parse(text);

    Set<Long> nums = new HashSet<>(Set.of(0L));
    while (true) {
      Set<Long> nexts = nums
        .stream()
        .flatMap(n -> buttons.stream().map(b -> b.eval(n)).filter(m -> m <= 9999))
        .collect(toCollection(HashSet::new));
      nexts.removeAll(nums);
      if (nexts.isEmpty()) {
        break;
      } else {
        nums.addAll(nexts);
      }
    }

    return nums.stream().mapToLong(n -> n).sum();

  }


  private List<Button> parse(String text) {
    return Pattern.compile("\\[(.*?)\\]").matcher(text).results().map(r -> r.group(1)).map(Button::new).toList();
  }



}
