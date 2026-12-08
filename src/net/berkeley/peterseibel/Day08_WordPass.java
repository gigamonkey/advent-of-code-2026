package net.berkeley.peterseibel;

import static java.util.Arrays.binarySearch;
import static java.lang.Long.parseLong;
import static java.lang.Integer.parseInt;
import static java.lang.Math.*;
import static java.util.Arrays.stream;
import static java.util.stream.Collectors.*;
import static java.util.stream.Gatherers.*;

import module java.base;

public class Day08_WordPass extends Solution<List<String>, String> {

  private record Spec(String seed, int start, int length) {}

  public Day08_WordPass() {
    super(8, Data::asLines, Data::asString);
  }

  public String part1(List<String> lines) {
    Spec spec = parseInput(lines);
    StringBuilder buf = new StringBuilder(spec.seed());
    int targetLength = spec.start() + spec.length();
    int n = 1;
    while (buf.length() < targetLength) {
      StringBuilder part = new StringBuilder(buf.substring(n - 1, 2 * n - 1));
      buf.append(part.reverse().toString());
      n++;
    }
    return buf.substring(spec.start() - 1, spec.start() - 1 + spec.length());
  }

  public String part2(List<String> lines) {
    long extra = 100_000_000_000_000L;

    Spec spec = parseInput(lines);
    long limit = extra + spec.start() + spec.length();
    long i = 1;
    long sum = 0;
    List<Long> nums = new ArrayList<>(List.of(0L));
    while (sum < limit) {
      sum += i++;
      nums.add(sum);
    }

    long[] breaks = nums.stream().mapToLong(n -> n).toArray();

    StringBuilder buf = new StringBuilder();
    long start = spec.start() + extra;
    for (int j = 0; j < spec.length(); j++) {
      buf.append(findLetter(spec.seed(), start + j, breaks));
    }

    return buf.toString();
  }

  // N.B. we're using 1-based indices. idx is an actual index
  private String findLetter(String seed, long idx, long[] breaks) {
    if (idx <= seed.length()) {
      return Data.letter(seed, (int) (idx - 1));
    } else {
      // Character at idx came from some earlier segment which we can determine
      // with the breaks array.

      long vIdx = idx - seed.length();   // index into generated segment after the seed
      int  c = chunk(vIdx, breaks);      // find which chunk this index came from. Also the actual index where the chunk starts.
      long pIdx = c + (breaks[c] - vIdx); // an actual index

      return findLetter(seed, pIdx, breaks);
    }
  }

  // Index into breaks where this index falls.
  private int chunk(long i, long[] breaks) {
    int p = binarySearch(breaks, i);
    return p < 0 ? -1 - p : p;
  }



  private Spec parseInput(List<String> lines) {
    return new Spec(afterColon(lines.get(0)), parseInt(afterColon(lines.get(1))), parseInt(afterColon(lines.get(2))));
  }

  private String afterColon(String s) {
    return s.substring(s.indexOf(": ") + 2);
  }
}
