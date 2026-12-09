package net.berkeley.peterseibel;

import static java.lang.Integer.parseInt;
import static java.lang.Math.*;
import static java.util.stream.Collectors.*;
import static java.util.stream.Gatherers.*;
import static java.util.stream.IntStream.range;
import static net.berkeley.peterseibel.Data.letter;

import module java.base;

public class Day08_WordPass extends Solution<List<String>, String> {

  private record Spec(String seed, int start, int length) {}

  public Day08_WordPass() {
    super(8, Data::asLines, Data::asString);
  }

  public String part1(List<String> lines) {
    return extract(lines, 0);
  }

  public String part2(List<String> lines) {
    return extract(lines, 100_000_000_000_000L);
  }

  private String extract(List<String> lines, long extra) {
    Spec spec = parseInput(lines);
    long start = spec.start() + extra;
    String seed = spec.seed();
    return range(0, spec.length()).mapToObj(i -> findLetter(seed, start + i)).collect(joining());
  }

  // Find the letter at the 1-based index into the sequence of generated text.
  private String findLetter(String seed, long idx) {
    if (idx <= seed.length()) {
      return letter(seed, (int) (idx - 1));
    } else {
      // The letter at idx was copied from some earlier position in the
      // generated text. To start with, it was from the n-character chunk that
      // started at position n for some n. Then within that chunk we can
      // determine where taking account of the reversing.

      // Index into text generated after the seed, which is made up of chunks of
      // increasing size. The length of the generated text up to the nth chunk
      // is the nth triangular number.
      long j = idx - seed.length();

      // Find the number of the chunk the letter at j came from, which is both
      // the actual index of where the chunk starts and the size of the chunk.
      long c = chunk(j);

      // Compute the specific index within the chunk where the letter at idx
      // came from and recurse to find out where *that* letter came from.
      return findLetter(seed, c + triangular(c) - j);
    }
  }

  // Compute the nth triangular number
  private long triangular(long c) {
    return (c * (c + 1)) / 2;
  }

  // Find the chunk that a given index in the generated sequence came from.
  private int chunk(long i) {
    if (i <= 0) return 0;

    long low = 1;
    long high = 1;

    while ((high * (high + 1)) / 2 < i) {
      low = high;
      high <<= 1;
    }

    while (low < high) {
      long mid = (low + high) / 2;
      if ((mid * (mid + 1)) / 2 < i) {
        low = mid + 1;
      } else {
        high = mid;
      }
    }
    return (int) low;
  }

  private Spec parseInput(List<String> lines) {
    return new Spec(afterColon(lines.get(0)), parseInt(afterColon(lines.get(1))), parseInt(afterColon(lines.get(2))));
  }

  private String afterColon(String s) {
    return s.substring(s.indexOf(": ") + 2);
  }
}
