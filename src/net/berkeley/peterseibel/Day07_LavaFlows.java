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

    private Coord offsetTo(Coord other) {
      return new Coord(other.row - row, other.col - col);
    }

    private Coord negate() {
      return new Coord(-row, -col);
    }
  }

  private interface Expression {
    public String name();
    public Coord eval(Map<String, Expression> env);
    public void trace(Map<String, Expression> env, int level);
  }

  private record At(String name, Coord coord) implements Expression {
    public Coord eval(Map<String, Expression> env) {
      return coord;
    }
    public void trace(Map<String, Expression> env, int level) {
      IO.println(" ".repeat(2 * level) + this);
    }
  }

  private record From(String name, Coord delta, String ref) implements Expression {

    public Coord eval(Map<String, Expression> env) {
      return env.get(ref).eval(env).offset(delta);
    }

    public void trace(Map<String, Expression> env, int level) {
      IO.println(" ".repeat(2 * level) + this);
      if (env.containsKey(ref)) {
        env.get(ref).trace(env, level + 1);
      } else {
        notBound(ref, level + 1);
      }
    }

    public Expression reverse() {
      return new From(ref, new Coord(-delta.row(), -delta.col()), name);
    }
  }

  private record Between(String name, String a, String b) implements Expression {
    public Coord eval(Map<String, Expression> env) {
      return env.get(a).eval(env).halfway(env.get(b).eval(env));
    }

    public void trace(Map<String, Expression> env, int level) {
      IO.println(" ".repeat(2 * level) + this);
      if (env.containsKey(a)) {
        env.get(a).trace(env, level + 1);
      } else {
        notBound(a, level + 1);
      }
      if (env.containsKey(b)) {
        env.get(b).trace(env, level + 1);
      } else {
        notBound(b, level + 1);
      }
    }
  }


  private static void notBound(String name, int level) {
    IO.println(" ".repeat(2 * level) + "%s not bound".formatted(name));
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
    var env = lines.stream().map(Statement::compile).collect(toMap(Expression::name, e -> e, (a, b) -> a));
    var c = env.get("SHOVEL").eval(env);
    return "%d,%d".formatted(c.row(), c.col());
  }

  public String part2(List<String> lines) {
    if (lines.size() < 10) return "nothing";

    var all = lines.stream().map(Statement::compile).collect(toList());

    Map<String, Coord> solved = new HashMap<>();

    while (!solved.containsKey("X")) {
      List<Expression> unsolved = new ArrayList<>();

      for (Expression e : all) {
        if (e instanceof At a) {
          // Ats are automatically solved
          solved.put(a.name(), a.coord());
          IO.println("Solved %s from AT".formatted(a.name()));

        } else if (e instanceof From f) {
          String name = f.name();
          String ref = f.ref();

          // Froms can solve either side.
          if (!solved.containsKey(name) && solved.containsKey(ref)) {
            solved.put(name, solved.get(ref).offset(f.delta()));
            IO.println("Solved %s from as name of FROM".formatted(name));

          } else if (!solved.containsKey(ref) && solved.containsKey(name)) {
            solved.put(ref, solved.get(name).offset(f.delta().negate()));
            IO.println("Solved %s from as ref of FROM".formatted(ref));

          } else {
            unsolved.add(f);
            //IO.println("%s still unsolved".formatted(f));
          }

        } else if (e instanceof Between between) {
          String name = between.name();
          String a = between.a();
          String b = between.b();

          if (!solved.containsKey(name) && solved.containsKey(a) && solved.containsKey(b)) {
            solved.put(name, solved.get(a).halfway(solved.get(b)));
            IO.println("Solved %s from as name of BETWEEN".formatted(name));

          } else if (!solved.containsKey(a) && solved.containsKey(name) && solved.containsKey(b)) {
            var offset = solved.get(name).offsetTo(solved.get(b));
            solved.put(a, solved.get(name).offset(offset.negate()));
            IO.println("Solved %s from as a of BETWEEN".formatted(a));

          } else if (!solved.containsKey(b) && solved.containsKey(name) && solved.containsKey(a)) {
            var offset = solved.get(name).offsetTo(solved.get(a));
            solved.put(b, solved.get(name).offset(offset.negate()));
            IO.println("Solved %s from as b of BETWEEN".formatted(b));

          } else {
            unsolved.add(between);
            //IO.println("%s still unsolved".formatted(between));
          }
        }
      }
      IO.println("Started with %d; now %d".formatted(all.size(), unsolved.size()));

      if (all.size() == unsolved.size()) break;
      all = unsolved;
    }

    var c = solved.get("X");
    return "%d,%d".formatted(c.row(), c.col());
  }
}
