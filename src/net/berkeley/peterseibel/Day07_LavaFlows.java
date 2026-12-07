package net.berkeley.peterseibel;

import static java.lang.Long.parseLong;
import static java.lang.Integer.parseInt;
import static java.lang.Math.*;
import static java.util.Arrays.stream;
import static java.util.stream.Collectors.*;
import static java.util.stream.Gatherers.*;

import module java.base;

public class Day07_LavaFlows extends Solution<List<String>, String> {

  // A is at 10606,13707
  // B is +17,-161 from A
  // C is -91,+60 from D
  // E is at 10379,13888
  // G is +0,-0 from H
  // SHOVEL is between F and C
  // F is at 9960,13817
  // D is between E and B

  private record Coord(int row, int col) {
    private Coord halfway(Coord other) {
      return new Coord((row + other.row) / 2, (col + other.col) / 2);
    }

    private Coord offset(Coord other) {
      return new Coord(row + other.row, col + other.col);
    }
  }

  private interface Expression {
    public String name();
    public Coord eval(Map<String, Expression> env);
  }

  private record At(String name, Coord coord) implements Expression {
    public Coord eval(Map<String, Expression> env) {
      return coord;
    }
  }

  private record From(String name, Coord delta, String ref) implements Expression {
    public Coord eval(Map<String, Expression> env) {
      return env.get(ref).eval(env).offset(delta);
    }
  }

  private record Between(String name, String a, String b) implements Expression {
    public Coord eval(Map<String, Expression> env) {
      return env.get(a).eval(env).halfway(env.get(b).eval(env));
    }
  }

  private enum Statement {
    AT("(\\w+) is at (\\d+),(\\d+)") {
      public Expression toExpression(Matcher m) {
        String name = m.group(1);
        int row = parseInt(m.group(2));
        int col = parseInt(m.group(3));
        return new At(name, new Coord(row, col));
      }
    },

    FROM("(\\w+) is ([+-]\\d+),([+-]\\d+) from (\\w+)") {
      public Expression toExpression(Matcher m) {
        String name = m.group(1);
        int dr = parseInt(m.group(2));
        int dc = parseInt(m.group(3));
        String ref = m.group(4);
        return new From(name, new Coord(dr, dc), ref);
      }
    },

    BETWEEN("(\\w+) is between (\\w+) and (\\w+)") {
      public Expression toExpression(Matcher m) {
        String name = m.group(1);
        String a = m.group(2);
        String b = m.group(3);
        return new Between(name, a, b);
      }
    };

    private Pattern pattern;

    private Statement(String pattern) {
      this.pattern = Pattern.compile("^%s$".formatted(pattern));
    }

    public abstract Expression toExpression(Matcher m);

    private static Expression compile(String line) {
      record SpecMatcher(Statement spec, Matcher matcher) {}

      return Arrays.stream(values())
          .map(spec -> new SpecMatcher(spec, spec.pattern.matcher(line)))
          .filter(sm -> sm.matcher().matches())
          .findFirst()
          .map(sm -> sm.spec().toExpression(sm.matcher()))
          .get();
    }
  }

  public Day07_LavaFlows() {
    super(7, Data::asLines, Data::asString);
  }

  public String part1(List<String> lines) {
    var env = lines.stream().map(Statement::compile).collect(toMap(Expression::name, e -> e, (a, b) -> b));
    var c = env.get("SHOVEL").eval(env);
    return "%d,%d".formatted(c.row(), c.col());
  }

  public String part2(List<String> lines) {
    return "";
  }



}
