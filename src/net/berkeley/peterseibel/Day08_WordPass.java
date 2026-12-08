package net.berkeley.peterseibel;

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
    return "";
  }

  private Spec parseInput(List<String> lines) {
    return new Spec(afterColon(lines.get(0)), parseInt(afterColon(lines.get(1))), parseInt(afterColon(lines.get(2))));
  }

  private String afterColon(String s) {
    return s.substring(s.indexOf(": ") + 2);
  }
}
