# Operating Systems Problems

[![CI](https://github.com/AmirrezaBakhshi/OS-problems/actions/workflows/ci.yml/badge.svg)](https://github.com/AmirrezaBakhshi/OS-problems/actions/workflows/ci.yml)

A collection of operating-systems concepts implemented in Java. The current example demonstrates the **Dining Philosophers** synchronization problem using threads and semaphores.

## Dining Philosophers

Five philosophers alternate between thinking and eating. Each philosopher needs the two adjacent forks, and each fork can be held by only one philosopher at a time.

The implementation demonstrates:

- Mutual exclusion using one binary semaphore per fork
- Deadlock prevention with a room semaphore that admits at most N-1 philosophers
- Consistent fork acquisition order
- Interruptible acquisition and guaranteed permit release with `finally`
- A bounded simulation so the program and automated tests terminate predictably

### Run

Requirements: Java 17+ and Maven 3.8+.

```bash
mvn clean verify
mvn package
java -cp target/classes dev.amirreza.os.DiningPhilosophers 5
```

The optional argument is the number of eating rounds per philosopher; it defaults to 3. The program reports the total meals completed.

## Project structure

```text
src/
├── main/java/dev/amirreza/os/DiningPhilosophers.java
└── test/java/dev/amirreza/os/DiningPhilosophersTest.java
```

## Tests and CI

JUnit tests cover expected meal counts, zero rounds, invalid input, and bounded completion. GitHub Actions runs `mvn clean verify` on pushes and pull requests.

## Scope

This repository is intended as a compact educational collection of operating-systems problems. Additional problems can be added as separate, independently testable examples.
