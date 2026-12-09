package net.berkeley.peterseibel;

import static java.lang.Integer.parseInt;
import static java.lang.Math.*;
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

    private Coord add(Coord other) {
      return new Coord(row + other.row, col + other.col);
    }

    private Coord subtract(Coord other) {
      return new Coord(row - other.row, col - other.col);
    }

    private Coord half() {
      return new Coord(row / 2, col / 2);
    }

    private Coord twice() {
      return new Coord(row * 2, col * 2);
    }
  }

  private interface Statement {
    public String name();

    public Coord eval(Map<String, Statement> env);

    public void trace(Map<String, Statement> env, int level);

    public Stream<Equation> equations();
  }

  private record At(String name, Coord coord) implements Statement {
    public Coord eval(Map<String, Statement> env) {
      return coord;
    }

    public void trace(Map<String, Statement> env, int level) {
      IO.println(" ".repeat(2 * level) + this);
    }

    public Stream<Equation> equations() {
      return Stream.of(new Equation(name, new Literal(coord)));
    }
  }

  private record From(String name, Coord delta, String ref) implements Statement {

    public Coord eval(Map<String, Statement> env) {
      return env.get(ref).eval(env).offset(delta);
    }

    public void trace(Map<String, Statement> env, int level) {
      IO.println(" ".repeat(2 * level) + this);
      if (env.containsKey(ref)) {
        env.get(ref).trace(env, level + 1);
      } else {
        notBound(ref, level + 1);
      }
    }

    public Statement reverse() {
      return new From(ref, new Coord(-delta.row(), -delta.col()), name);
    }

    public Stream<Equation> equations() {
      return Stream.of(
          new Equation(name, new Add(new Variable(ref), new Literal(delta))),
          new Equation(ref, new Subtract(new Variable(name), new Literal(delta))));
    }
  }

  private record Between(String name, String a, String b) implements Statement {
    public Coord eval(Map<String, Statement> env) {
      return env.get(a).eval(env).halfway(env.get(b).eval(env));
    }

    public void trace(Map<String, Statement> env, int level) {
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

    public Stream<Equation> equations() {
      return Stream.of(
          new Equation(name, new Half(new Add(new Variable(a), new Variable(b)))),
          new Equation(a, new Subtract(new Twice(new Variable(name)), new Variable(b))),
          new Equation(b, new Subtract(new Twice(new Variable(name)), new Variable(a))));
    }
  }

  private interface Expression {
    public Optional<Coord> value(Map<String, Coord> env);

    public Optional<Expression> rewrite(Map<String, Coord> env);
  }

  private record Literal(Coord coord) implements Expression {
    public Optional<Coord> value(Map<String, Coord> env) {
      return Optional.of(coord);
    }

    public Optional<Expression> rewrite(Map<String, Coord> env) {
      return Optional.of(this);
    }
  }

  private record Variable(String name) implements Expression {
    public Optional<Coord> value(Map<String, Coord> env) {
      return Optional.ofNullable(env.get(name));
    }

    public Optional<Expression> rewrite(Map<String, Coord> env) {
      return Optional.ofNullable(env.get(name)).map(Literal::new);
    }
  }

  private record Add(Expression a, Expression b) implements Expression {
    public Optional<Coord> value(Map<String, Coord> env) {
      return a.value(env).flatMap(c1 -> b.value(env).map(c2 -> c1.add(c2)));
    }

    public Optional<Expression> rewrite(Map<String, Coord> env) {
      return a.rewrite(env).flatMap(e1 -> b.rewrite(env).map(e2 -> new Add(e1, e2)));
    }
  }

  private record Subtract(Expression a, Expression b) implements Expression {
    public Optional<Coord> value(Map<String, Coord> env) {
      return a.value(env).flatMap(c1 -> b.value(env).map(c2 -> c1.subtract(c2)));
    }

    public Optional<Expression> rewrite(Map<String, Coord> env) {
      return a.rewrite(env).flatMap(e1 -> b.rewrite(env).map(e2 -> new Subtract(e1, e2)));
    }
  }

  private record Twice(Expression e) implements Expression {
    public Optional<Coord> value(Map<String, Coord> env) {
      return e.value(env).map(c -> c.twice());
    }

    public Optional<Expression> rewrite(Map<String, Coord> env) {
      return e.rewrite(env).map(e -> new Twice(e));
    }
  }

  private record Half(Expression e) implements Expression {
    public Optional<Coord> value(Map<String, Coord> env) {
      return e.value(env).map(c -> c.half());
    }

    public Optional<Expression> rewrite(Map<String, Coord> env) {
      return e.rewrite(env).map(e -> new Half(e));
    }
  }

  private record Equation(String name, Expression exp) {}

  private static void notBound(String name, int level) {
    IO.println(" ".repeat(2 * level) + "%s not bound".formatted(name));
  }

  private enum StatementSpec {
    AT("(\\w+) is at (\\d+),(\\d+)") {
      public Statement toStatement(Matcher m) {
        String name = m.group(1);
        int row = parseInt(m.group(2));
        int col = parseInt(m.group(3));
        return new At(name, new Coord(row, col));
      }
    },

    FROM("(\\w+) is ([+-]\\d+),([+-]\\d+) from (\\w+)") {
      public Statement toStatement(Matcher m) {
        String name = m.group(1);
        int dr = parseInt(m.group(2));
        int dc = parseInt(m.group(3));
        String ref = m.group(4);
        return new From(name, new Coord(dr, dc), ref);
      }
    },

    BETWEEN("(\\w+) is between (\\w+) and (\\w+)") {
      public Statement toStatement(Matcher m) {
        String name = m.group(1);
        String a = m.group(2);
        String b = m.group(3);
        return new Between(name, a, b);
      }
    };

    private Pattern pattern;

    private StatementSpec(String pattern) {
      this.pattern = Pattern.compile("^%s$".formatted(pattern));
    }

    public abstract Statement toStatement(Matcher m);

    private static Statement compile(String line) {
      record SpecMatcher(StatementSpec spec, Matcher matcher) {}

      return Arrays.stream(values())
          .map(spec -> new SpecMatcher(spec, spec.pattern.matcher(line)))
          .filter(sm -> sm.matcher().matches())
          .findFirst()
          .map(sm -> sm.spec().toStatement(sm.matcher()))
          .get();
    }
  }

  public Day07_LavaFlows() {
    super(7, Data::asLines, Data::asString);
  }

  public String part1(List<String> lines) {
    var env = lines.stream().map(StatementSpec::compile).collect(toMap(Statement::name, e -> e, (a, b) -> a));
    var c = env.get("SHOVEL").eval(env);
    return "%d,%d".formatted(c.row(), c.col());
  }

  public String Xpart2X(List<String> lines) {
    if (lines.size() < 10) return "nothing";

    var all = lines.stream().map(StatementSpec::compile).collect(toList());

    Map<String, Coord> solved = new HashMap<>();

    while (!solved.containsKey("X")) {
      List<Statement> unsolved = new ArrayList<>();

      for (Statement e : all) {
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
            // IO.println("%s still unsolved".formatted(f));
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
            // IO.println("%s still unsolved".formatted(between));
          }
        }
      }
      IO.println("Started with %d; now %d".formatted(all.size(), unsolved.size()));

      if (all.size() == unsolved.size()) break;
      all = unsolved;
    }

    IO.println("\n".repeat(10));

    for (Statement e : all) {
      if (e instanceof From from) {
        String name = fill(from.name(), solved);
        String ref = fill(from.ref(), solved);
        IO.println("%s is %s from %s".formatted(name, nice(from.delta()), ref));
      } else if (e instanceof Between between) {
        String name = fill(between.name(), solved);
        String a = fill(between.a(), solved);
        String b = fill(between.b(), solved);
        IO.println("%s is between %s and %s".formatted(name, a, b));
      }
    }

    return nice(solved.get("X"));
  }

  // 1. Translate statements to equations.

  // 2. Repeatedly solve equations, putting the variables into env. May take
  // multiple passes because a variable defined late in one pass, may then
  // unlock equations that couldn't be solved earlier. Keep only unsolved
  // equations.

  // 3. Rewrite unsolved equations by replacing any variable references to
  // solved variables. This won't solve anything new but it may make some right
  // hand sides the same.

  // 4. Remove aliases by grouping equations by the right hand side, i.e.
  // variables that have the same definition and make a table of aliases. Then
  // for each group, pick on variable (maybe first in a sorted list) and make a
  // table with the other variables as keys and the canonical name as the value.
  // Then rewrite equations replacing any aliased variables with the canonical
  // name. Also add to the rewritten equations

  // Also find any variables that are
  // literally the same (equations like: a = b). For each set of equivalent
  // variables



  public String part2(List<String> lines) {
    if (lines.size() < 10) return "nothing";

    List<Equation> allEquations =
        lines.stream().map(StatementSpec::compile).flatMap(s -> s.equations()).collect(toList());

    Map<String, Coord> env = new HashMap<>();

    // Not done until nothing changes.
    boolean done = false;

    while (!done) {
      List<Equation> unsolved = new ArrayList<>();
      done = true;

      for (Equation e : allEquations) {
        // First check if the equation is solved. If so, update the env with the
        // solution and don't add the equation to the unsolved list.
        Optional<Coord> v = e.exp().value(env);
        if (v.isPresent()) {
          env.put(e.name(), v.get());
          done = false;
        } else {
          unsolved.add(e);
        }
      }
      allEquations = unsolved;

      // Rewrite equations to replace solved variables with their values. They
      // won't be solved yet because


      // may be equations that use solved variables that are not themselves
      // solved. (e.g. a = 2b - c where c is known or something)

      // Rewrite equations to replace aliases with canonical names. (These will
      // be unsolved equations variables whose names

    }

    // IO.println(env);

    IO.println(allEquations.stream().filter(e -> e.name().equals("X")).toList());
    IO.println(allEquations.stream().filter(e -> e.name().equals("DPKR")).toList());
    IO.println(allEquations.stream().filter(e -> e.name().equals("MFPM")).toList());
    IO.println(allEquations.stream().filter(e -> e.name().equals("RGH")).toList());
    IO.println(allEquations.stream().filter(e -> e.name().equals("PNHQ")).toList());
    IO.println(allEquations.stream().filter(e -> e.name().equals("B")).toList());

    // return nice(solved.get("X"));
    return "???";
  }

  private void dealias(List<Equation> eqns) {
    // Make Map<Expression, Set<String>>, where the values are the variable
    // names with the same experession.
    Map<Expression, Set<String>> aliases =
        eqns.stream().collect(groupingBy(Equation::exp, mapping(Equation::name, toSet())));

    // Reverse map to Map<String, String> with entries with each variable in a
    // set of equivalent variables as the key and the lexicographically smallest
    // name in the set as the value. Can skip the entry of the canonical
    // variable since we don't need to rewrite variables to themselves.

    // Then rewrite each equation to replace any variables that are in the
    // aliases table with the canonical variable name.

    // Flat map all the unsolved statements into equations.

    // Find variables that have the same definition.

    // Pick a new name and replace all occurrences of any of the equivalent
    // variables with the new name.

    // Repeat until no aliases are found. (There may be more because some
    // definitions that used to refer to different variables now refer to the
    // same ones).
  }

  private String nice(Coord c) {
    return "%d,%d".formatted(c.row(), c.col());
  }

  private static String fill(String name, Map<String, Coord> solved) {
    if (solved.containsKey(name)) {
      var c = solved.get(name);
      return "%d,%d".formatted(c.row(), c.col());
    } else {
      return name;
    }
  }
}
