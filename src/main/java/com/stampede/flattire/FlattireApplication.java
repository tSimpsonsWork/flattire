package com.stampede.flattire;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import tools.jackson.databind.ObjectMapper;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@SpringBootApplication
public class FlattireApplication {
    private static final String ANSI_RESET = "\u001B[0m";
    private static final List<String> THREAD_COLORS = List.of(
            "\u001B[94m", // bright blue
            "\u001B[92m", // bright green
            "\u001B[95m", // bright magenta
            "\u001B[96m", // bright cyan
            "\u001B[91m"  // bright red
    );

    public static void main(String[] args) {
        // IntelliJ Program arguments: --lesson=fundamentals, --lesson=threads,
        // --lesson=modern, --lesson=compare, or --lesson=spring.
        // With no selection, run every teaching section as before.
        String selectedLesson = "all";
        for (String arg : args) {
            if (arg.startsWith("--lesson=")) {
                selectedLesson = arg.substring("--lesson=".length());
            }
        }

        // The Java-only thread lesson should not start Tomcat just to close it afterward.
        ConfigurableApplicationContext context = "threads".equals(selectedLesson)
                ? null
                : SpringApplication.run(FlattireApplication.class, args);

        switch (selectedLesson) {
            case "fundamentals" -> runFundamentals();
            case "threads" -> runThreadLessons();
            case "modern" -> runModernJava();
            case "compare" -> showTraditionalVsModern();
            case "spring" -> runSpringConcepts(context);
            case "all" -> {
                runFundamentals();
                runThreadLessons();
                runModernJava();
                runSpringConcepts(context);
            }
            default -> System.out.println("Unknown --lesson value: " + selectedLesson
                    + ". Choose fundamentals, threads, modern, compare, spring, or all.");
        }
    }

    private static void runFundamentals() {
        System.out.println("\n========== PART I: JAVA FUNDAMENTALS ==========");
        showToolchainAndTypes();
        showMethods();
        showControlFlow();
        showObjectsAndInterfaces();
        showModifiersAndStaticMemory();
        showCollections();
        showEnums();
        showExceptions();
        showThreads();
        showTernary();
    }

    private static void runModernJava() {
        System.out.println("\n========== PART II: JAVA 8 TO 17 ==========");
        showLambdas();
        showOptionals();
        showStreams();
        showRecords();
        showTraditionalVsModern();
    }

    private static void runSpringConcepts(ConfigurableApplicationContext context) {
        System.out.println("\n========== PART III: SPRING CONCEPTS ==========");
        System.out.println("@SpringBootApplication -> configuration + component scanning + auto-configuration");
        System.out.println("SpringApplication.run(...) -> ConfigurableApplicationContext");
        System.out.println("context.getBean(FlattireApplication.class) -> managed bean exists: "
                + (context.getBean(FlattireApplication.class) != null));
        System.out.println("Maven reads pom.xml at build time; Spring creates beans at application startup.");
        showDtoJson(context.getBean(ObjectMapper.class));
        showLogging();
    }

    private static void showToolchainAndTypes() {
        System.out.println("\n+---------------- JVM, PACKAGES, TYPES ----------------+");
        System.out.println("FlattireApplication.java --javac--> .class bytecode --JVM--> running program");
        System.out.println("JDK = compiler + tools + runtime | JVM = executes bytecode and manages memory");
        System.out.println("JRE = runtime concept (JVM + libraries); a JDK includes the runtime needed to run code.");
        System.out.println("HTTPS example: server certificate -> Java truststore (often cacerts) -> TLS trust check.");
        System.out.println("cacerts holds trusted certificates, not your app password; never disable TLS checks to fix trust.");
        System.out.println("package -> namespace for related classes: " + FlattireApplication.class.getPackageName());

        int count = 3;
        double price = 2.5;
        boolean ready = true;
        char grade = 'A';
        String language = "Java";
        System.out.println("int count = 3 -> primitive int -> " + count);
        System.out.println("double price = 2.5 -> primitive double -> " + price);
        System.out.println("boolean ready = true -> primitive boolean -> " + ready);
        System.out.println("char grade = 'A' -> primitive char -> " + grade);
        System.out.println("String language = \"Java\" -> object reference -> " + language);
        System.out.println("A reference can be null; a primitive int cannot. Objects are managed by the JVM.");
    }

    private static void showMethods() {
        System.out.println("\n+---------------- METHODS ----------------+");
        System.out.println("static int add(int left, int right) { return left + right; }");
        System.out.println("add(2, 3): int + int -> int -> " + add(2, 3));
        System.out.println("static void announce(String message) -> void: prints but returns no value");
        announce("Methods can return a value or perform an action.");
    }

    private static int add(int left, int right) {
        return left + right;
    }

    private static void announce(String message) {
        System.out.println("announce(\"" + message + "\") -> " + message);
    }

    private static void showControlFlow() {
        System.out.println("\n+---------------- IF / ELSE AND LOOPS ----------------+");
        int score = 82;
        if (score >= 60) {
            System.out.println("if (score >= 60) -> " + score + " passes");
        } else {
            System.out.println("else -> " + score + " needs practice");
        }

        String[] topics = {"Java", "Spring"};
        System.out.println("String[] topics -> " + List.of(topics));
        for (int index = 0; index < topics.length; index++) {
            System.out.println("for index " + index + " -> topics[index] = " + topics[index]);
        }
        for (String topic : topics) {
            System.out.println("enhanced for -> String topic = " + topic);
        }
        List.of(topics).forEach(topic -> System.out.println("List.forEach(lambda) -> " + topic));

        int remaining = 2;
        while (remaining > 0) {
            System.out.println("while (remaining > 0) -> " + remaining);
            remaining--;
        }
        System.out.println("Traditional for gives an index; enhanced for gives each value; forEach takes a lambda.");
    }

    private static void showObjectsAndInterfaces() {
        System.out.println("\n+---------------- CLASSES, OBJECTS, INTERFACES ----------------+");
        System.out.println("class Student extends Learner { private int points; ... }");
        Student student = new Student("Ada", 10);
        System.out.println("new Student(\"Ada\", 10) -> Student object -> points = " + student.points());
        Student sameStudent = student;
        Student anotherStudent = new Student("Ada", 10);
        System.out.println("sameStudent == student -> boolean -> " + (sameStudent == student));
        System.out.println("anotherStudent == student -> boolean -> " + (anotherStudent == student));
        System.out.println("References can point to one object; a second new Student is a different object.");
        student.addPoints(5);
        System.out.println("student.addPoints(5) -> void -> points now " + student.points());
        System.out.println("private points + addPoints() -> encapsulation protects changes to state");

        Learner learner = student;
        System.out.println("Learner learner = student; learner.role() -> String -> " + learner.role());
        System.out.println("Student inherits Learner; the Student override supplies the role at runtime.");

        StudentDto dto = new StudentDto(student.name(), student.points());
        System.out.println("record StudentDto(String name, int points) -> " + dto);
        System.out.println("dto.name() -> String -> " + dto.name() + " | dto.points() -> int -> " + dto.points());
        System.out.println("dto.equals(new StudentDto(\"Ada\", 15)) -> boolean -> "
                + dto.equals(new StudentDto("Ada", 15)));
        System.out.println("Student is a mutable object; StudentDto is a shallowly immutable data carrier.");

        System.out.println("interface GreetingFormatter { String format(StudentDto student); }");
        System.out.println("class FormalGreeting implements GreetingFormatter {");
        System.out.println("    public String format(StudentDto student) { return \"Good day, \" + student.name() + \".\"; }");
        System.out.println("}");
        GreetingFormatter formatter = new FormalGreeting();
        System.out.println("FormalGreeting.format(dto) -> String -> " + formatter.format(dto));
        formatter = new CasualGreeting();
        System.out.println("CasualGreeting.format(dto) -> String -> " + formatter.format(dto));
        System.out.println("The interface variable stays the same; the implementation changes the result.");
    }

    private static void showModifiersAndStaticMemory() {
        System.out.println("\n+---------------- ACCESS, FINAL, STATIC, MEMORY ----------------+");
        VisibilityExample example = new VisibilityExample("Ada");
        VisibilityChild child = new VisibilityChild("Bea");
        System.out.println("private String name -> only VisibilityExample accesses the field directly");
        System.out.println("public publicName() -> String -> " + example.publicName());
        System.out.println("protected role() -> String -> subclass override returns " + child.role());
        System.out.println("no modifier: packageHint() -> String -> " + example.packageHint());
        System.out.println("public = broad API | protected = package + subclasses | no modifier = package | private = class");
        System.out.println("A public member is usable only where its enclosing type is visible.");

        final List<String> topics = new ArrayList<>(List.of("Java"));
        topics.add("Spring");
        System.out.println("final List<String> topics -> same reference, mutable contents -> " + topics);
        System.out.println("final variable cannot be reassigned; final does NOT make its object immutable.");
        System.out.println("final class cannot be extended; final method cannot be overridden.");
        System.out.println("VisibilityExample.course() -> static String shared at class level -> "
                + VisibilityExample.course());
        System.out.println("Each new VisibilityExample has its own name; static members belong to the class.");
        System.out.println("static final String constant = good for a small, immutable shared value.");
        System.out.println("DON'T execute: static final List<byte[]> CACHE = new ArrayList<>(); add forever");
        System.out.println("Static references can retain heap objects; final does not cap a collection.");
        System.out.println("DO: bound/evict cache entries, avoid global per-request data, measure retention after GC.");
        System.out.println("Mutable static state is shared across threads; design concurrency rules too.");
        System.out.println("A static method does not cause OOM; unbounded reachable data can.");
    }

    private static void showDtoJson(ObjectMapper objectMapper) {
        System.out.println("\n+---------------- REQUEST / RESPONSE DTO AND JSON ----------------+");
        System.out.println("DTO = Data Transfer Object: selected fields crossing a boundary.");
        System.out.println("Client JSON -> deserialize -> TeachingStudentRequest -> map -> TeachingStudentResponse");
        System.out.println("TeachingStudentResponse -> serialize -> JSON response body");
        String requestJson = "{\"name\":\"Ada\",\"points\":10}";
        System.out.println("sample request JSON String -> " + requestJson);
        try {
            TeachingStudentRequest request = objectMapper.readValue(requestJson, TeachingStudentRequest.class);
            System.out.println("readValue(json, TeachingStudentRequest.class) -> TeachingStudentRequest -> " + request);
            TeachingStudentResponse response = new TeachingStudentResponse(42L, request.name(), request.points());
            System.out.println("map request -> response DTO (example ID, no database write) -> " + response);
            String responseJson = objectMapper.writeValueAsString(response);
            System.out.println("writeValueAsString(response) -> String JSON -> " + responseJson);
            System.out.println("@RequestBody commonly deserializes request JSON; @RestController serializes returned DTO.");
            System.out.println("Request DTO = client-allowed input; response DTO = fields intentionally exposed.");
            try {
                objectMapper.readValue("{broken", TeachingStudentRequest.class);
            } catch (Exception badJson) {
                System.out.println("Malformed JSON -> deserialization error before normal controller logic: "
                        + badJson.getClass().getSimpleName());
            }
            System.out.println("Valid JSON syntax is not validation or authorization; check fields and permissions separately.");
        } catch (Exception exception) {
            System.out.println("JSON teaching example failed: " + exception.getClass().getSimpleName());
        }
    }

    private static void showThreads() {
        System.out.println("\n+---------------- THREADS ----------------+");
        Thread worker = new Thread(() -> System.out.println("worker Runnable.run() -> running on "
                + Thread.currentThread().getName()), "learning-worker");
        worker.start();
        try {
            worker.join();
            System.out.println("worker.join() -> void -> main waited for the worker to finish");
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.out.println("join interrupted -> preserve the interrupt flag for the caller");
        }
        System.out.println("start() launches a thread; calling run() directly stays on the current thread.");
        System.out.println("Run --lesson=threads for race, starvation, deadlock, and interruption demos.");
    }

    private static void runThreadLessons() {
        System.out.println("\n========== THREADS: RUNNABLE DEMOS ==========");
        long lessonStarted = System.nanoTime();
        printThreadMethodGuide();
        System.out.println("Worker IDs 1-5 rotate through blue, green, magenta, cyan, and red.");
        System.out.println("Timing = end nanoTime - start nanoTime; ns / 1,000,000 = ms; ns / 1,000,000,000 = s.");
        System.out.println("These are elapsed wall times: waits and scheduling count, not just CPU work.");
        try {
            showThreadExecution();
            showThreadRace();
            showConcurrentMap();
            showThreadPoolStarvation();
            showDeadlockAvoidance();
            showThreadInterruption();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.out.println("Main thread interrupted; stopping the remaining demos.");
        } catch (ExecutionException | TimeoutException exception) {
            System.out.println("Thread demo failed: " + exception.getClass().getSimpleName());
        } finally {
            printElapsed("main lesson total", lessonStarted);
        }
    }

    private static void printThreadMethodGuide() {
        System.out.println("\nMETHOD GUIDE: example -> return type -> what happens");
        System.out.println("  new Thread(action, \"A\") -> Thread; object starts in NEW state");
        System.out.println("  action.run() -> void; calls the body on the current thread");
        System.out.println("  thread.start() -> void; schedules the body on a new thread");
        System.out.println("  thread.join() -> void; caller waits for that thread to finish");
        System.out.println("  Thread.currentThread() -> Thread; getName() -> String; getState() -> Thread.State");
        System.out.println("  thread.interrupt() -> void; signals cancellation; it does not forcibly stop a thread");
        System.out.println("  latch.countDown() -> void; subtract 1 | latch.await() -> void; wait for zero");
        System.out.println("  synchronized(lock) -> language block; one thread owns that lock at a time");
        System.out.println("  atomic.incrementAndGet() -> int; one safe increment");
        System.out.println("  map.merge(\"C2\", 1, Integer::sum) -> Integer; atomic update for this key");
        System.out.println("  Executors.newSingleThreadExecutor() -> ExecutorService with one worker");
        System.out.println("  pool.submit(() -> 42) -> Future<Integer>; task may run later");
        System.out.println("  future.get(150, MILLISECONDS) -> Integer; waits, or throws TimeoutException");
        System.out.println("  future.cancel(false) -> boolean; try to cancel without interrupting a running task");
        System.out.println("  pool.shutdown() -> void; stop new tasks | awaitTermination(1, SECONDS) -> boolean");
        System.out.println("  pool.shutdownNow() -> List<Runnable>; requests interruption of running tasks");
        System.out.println("  System.nanoTime() -> long; subtract two readings for elapsed time, not a clock date");
        System.out.println("  join()/await() can throw InterruptedException; timed get() can also time out.");
    }

    private static Thread timedThread(String name, Runnable action) {
        return new Thread(() -> {
            long started = System.nanoTime(); // Starts when the worker begins run(), not at new Thread().
            try {
                action.run();
            } finally {
                printElapsed(name, started);
            }
        }, name);
    }

    private static void threadPrint(String message) {
        String name = Thread.currentThread().getName();
        if ("main".equals(name)) {
            System.out.println(message);
            return;
        }
        int colorIndex = switch (name) {
            case "lesson-worker-1" -> 0;
            case "lesson-worker-2" -> 1;
            case "lesson-worker-3" -> 2;
            case "lesson-worker-4" -> 3;
            case "lesson-worker-5" -> 4;
            default -> Math.floorMod(name.hashCode(), THREAD_COLORS.size());
        };
        String color = THREAD_COLORS.get(colorIndex);
        System.out.println(color + message + ANSI_RESET);
    }

    private static void printElapsed(String label, long started) {
        long nanos = System.nanoTime() - started;
        threadPrint(String.format(Locale.ROOT, "%s elapsed -> %d ns -> %.3f ms -> %.9f s",
                label, nanos, nanos / 1_000_000.0, nanos / 1_000_000_000.0));
    }

    private static void showThreadExecution() throws InterruptedException {
        System.out.println("\n[1] run() on main; start() launches five numbered workers");
        System.out.println("Runnable is the work to do. Calling run() directly uses the caller's thread:");
        Runnable directCall = () -> System.out.println("direct run() -> "
                + Thread.currentThread().getName());
        long directStarted = System.nanoTime();
        directCall.run();
        printElapsed("main direct run()", directStarted);

        List<Thread> workers = new ArrayList<>();
        List<Integer> printOrder = new ArrayList<>();
        // All workers reach the gate before main releases them together.
        CountDownLatch allReady = new CountDownLatch(5);
        CountDownLatch startTogether = new CountDownLatch(1);
        System.out.println("Start order -> [1, 2, 3, 4, 5]");
        System.out.println("Each start() creates a separate execution path; each worker waits at one gate.");
        for (int id = 1; id <= 5; id++) {
            final int workerId = id;
            Thread worker = timedThread("lesson-worker-" + workerId, () -> {
                allReady.countDown();
                try {
                    startTogether.await();
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    return;
                }
                // Record and print as one action so the list matches the visible line order.
                synchronized (printOrder) {
                    printOrder.add(workerId);
                    threadPrint("worker id=" + workerId + " -> "
                            + Thread.currentThread().getName());
                }
            });
            workers.add(worker);
            if (workerId == 1) {
                System.out.println("worker 1 before start() -> Thread.State " + worker.getState());
            }
            worker.start();
        }
        try {
            allReady.await();
            System.out.println("All five reached the gate -> main releases them now.");
        } finally {
            startTogether.countDown();
        }
        for (Thread worker : workers) {
            worker.join();
        }
        System.out.println("Print order -> " + printOrder + " (may differ on another run)");
        System.out.println("worker 1 after join() -> Thread.State " + workers.get(0).getState());
        System.out.println("The scheduler chooses who runs next; even the original order is possible.");
        System.out.println("synchronized(printOrder) makes the recorded order match the worker-id lines.");
        System.out.println("join() waited for all five before main read the final print order.");
    }

    private static void showThreadRace() throws InterruptedException {
        System.out.println("\n[2] Race condition: two reads of 0, then two writes of 1");
        System.out.println("count++ means read -> add -> write; those are separate steps for a plain int.");
        int[] sharedCount = {0}; // One mutable heap object shared by both workers.
        CountDownLatch bothRead = new CountDownLatch(2);
        CountDownLatch allowWrites = new CountDownLatch(1);
        Runnable unsafeIncrement = () -> {
            int oldValue = sharedCount[0];
            threadPrint(Thread.currentThread().getName() + " reads " + oldValue);
            bothRead.countDown();
            try {
                allowWrites.await();
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                return;
            }
            sharedCount[0] = oldValue + 1;
            threadPrint(Thread.currentThread().getName() + " writes " + (oldValue + 1));
        };

        Thread first = timedThread("race-A", unsafeIncrement);
        Thread second = timedThread("race-B", unsafeIncrement);
        first.start();
        second.start();
        try {
            bothRead.await();
            System.out.println("Both workers already read 0 -> release them to write.");
        } finally {
            allowWrites.countDown(); // Never leave the workers parked if main is interrupted.
        }
        first.join();
        second.join();
        System.out.println("int[] sharedCount -> expected 2, actual " + sharedCount[0]);
        System.out.println("Both wrote 1, so one increment was lost. join() cannot repair that.");

        AtomicInteger safeCount = new AtomicInteger();
        Thread safeFirst = timedThread("atomic-A", () -> safeCount.incrementAndGet());
        Thread safeSecond = timedThread("atomic-B", () -> safeCount.incrementAndGet());
        safeFirst.start();
        safeSecond.start();
        safeFirst.join();
        safeSecond.join();
        System.out.println("AtomicInteger.incrementAndGet() -> actual " + safeCount.get());
        System.out.println("AtomicInteger makes each increment one indivisible update.");
        System.out.println("The latches only force the bad ordering for this demonstration.");
    }

    private static void showConcurrentMap() throws InterruptedException {
        System.out.println("\n[3] ConcurrentHashMap: count one key from two threads");
        System.out.println("Two workers each add 1 to key C2 a thousand times -> expected 2000.");
        ConcurrentHashMap<String, Integer> counts = new ConcurrentHashMap<>();
        Runnable count = () -> {
            for (int index = 0; index < 1_000; index++) {
                counts.merge("C2", 1, Integer::sum);
            }
        };
        Thread first = timedThread("map-A", count);
        Thread second = timedThread("map-B", count);
        first.start();
        second.start();
        first.join();
        second.join();
        System.out.println("map.get(\"C2\") -> Integer -> " + counts.get("C2") + " (expected 2000)");
        System.out.println("merge(key, 1, Integer::sum) -> insert 1 or atomically add 1 to that key.");
        System.out.println("A thread-safe map does not make a separate get() then put() atomic.");
        System.out.println("join() makes main wait before reading the final map value.");
    }

    private static void showThreadPoolStarvation()
            throws InterruptedException, ExecutionException, TimeoutException {
        System.out.println("\n[4] Starvation: one pool worker waits for work queued behind it");
        System.out.println("The pool has one worker. The outer task occupies it and submits an inner task.");
        ExecutorService pool = Executors.newSingleThreadExecutor();
        try {
            Future<String> outer = pool.submit(() -> {
                long outerStarted = System.nanoTime();
                try {
                    Future<Integer> inner = pool.submit(() -> 42);
                    threadPrint("outer worker -> inner is queued, but no worker is free to run it");
                    try {
                        inner.get(150, TimeUnit.MILLISECONDS);
                        return "unexpected: inner task ran while outer held the only worker";
                    } catch (TimeoutException expected) {
                        inner.cancel(false);
                        return "inner task stayed queued -> Future.get() timed out";
                    } catch (InterruptedException exception) {
                        Thread.currentThread().interrupt();
                        inner.cancel(true);
                        return "outer worker interrupted -> inner task cancelled";
                    }
                } finally {
                    printElapsed("pool outer task", outerStarted);
                }
            });
            System.out.println(outer.get(2, TimeUnit.SECONDS));
            System.out.println("The queued inner task was cancelled before running, so it has no run time.");
            System.out.println("get(timeout) only stops the wait; cancel(false) stops the queued inner task.");
            System.out.println("Fix -> do the inner work directly or structure tasks without this wait cycle.");
        } finally {
            pool.shutdown();
            if (!pool.awaitTermination(1, TimeUnit.SECONDS)) {
                pool.shutdownNow();
            }
            System.out.println("Pool cleanup -> stop accepting work, wait, then request interruption if needed.");
        }
    }

    private static void showDeadlockAvoidance() throws InterruptedException {
        System.out.println("\n[5] Deadlock: a lock order cycle, then a safe lock order");
        System.out.println("synchronized(lock) gives one thread that lock until its block exits.");
        System.out.println("Risk (not executed): A holds left -> waits right; B holds right -> waits left.");
        System.out.println("A: synchronized(left) { synchronized(right) { ... } }");
        System.out.println("B: synchronized(right) { synchronized(left) { ... } }");
        Object left = new Object();
        Object right = new Object();
        AtomicInteger completed = new AtomicInteger();
        Runnable safeWork = () -> {
            synchronized (left) {
                synchronized (right) {
                    completed.incrementAndGet();
                }
            }
        };
        Thread first = timedThread("lock-A", safeWork);
        Thread second = timedThread("lock-B", safeWork);
        first.start();
        second.start();
        first.join();
        second.join();
        System.out.println("Both lock left then right -> completed " + completed.get() + " of 2");
        System.out.println("A worker may wait for left, but it never holds right while waiting for left.");
        System.out.println("Fix -> use the same lock order everywhere; blocks release locks on exit.");
    }

    private static void showThreadInterruption() throws InterruptedException {
        System.out.println("\n[6] Cancellation: interrupt a waiting worker and join it");
        System.out.println("The worker waits on a latch that main will never open normally.");
        CountDownLatch workerStarted = new CountDownLatch(1);
        CountDownLatch neverReleased = new CountDownLatch(1);
        Thread waiting = timedThread("interrupt-worker", () -> {
            workerStarted.countDown();
            try {
                neverReleased.await();
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                threadPrint("worker caught InterruptedException -> restored flag and exited");
            }
        });
        waiting.start();
        try {
            workerStarted.await();
            System.out.println("main -> worker started; calling interrupt() to request a stop");
        } finally {
            waiting.interrupt(); // Release the worker even if main stops waiting early.
        }
        waiting.join();
        System.out.println("await() threw InterruptedException; worker restored its flag and returned.");
        System.out.println("interrupt() is a request, not a forced kill; join() confirms it finished.");
    }

    private static void showOptionals() {

        System.out.println("\n+---------------- OPTIONALS ----------------+");
        System.out.println("| Optional<T> = [ value ] OR [ empty ]     |");
        System.out.println("| empty != false; it means 'no T inside'  |");
        System.out.println("+------------------------------------------+");

        String possibleNull = null;
        Optional<String> safeValue = Optional.ofNullable(possibleNull);
        Optional<String> name = Optional.of("Ada");
        Optional<String> missingName = Optional.empty();
        System.out.println("Input -> operation -> return type -> result");
        System.out.println("null:String -> ofNullable -> Optional<String> -> " + safeValue);
        System.out.println("\"Ada\":String -> of -> Optional<String> -> " + name);
        System.out.println("no input -> empty() -> Optional<String> -> " + missingName);
        System.out.println("Optional<String> -> map(String::toUpperCase) -> Optional<String> -> " + name.map(String::toUpperCase));
        System.out.println("Optional<String> -> filter(Predicate<String>) -> Optional<String> -> " + name.filter(value -> value.length() > 3));
        System.out.println("Optional<String> -> orElse(String) -> String -> " + missingName.orElse("Guest"));
        System.out.println("Optional<String> -> orElseGet(Supplier<String>) -> String -> "
                + missingName.orElseGet(() -> "Generated guest"));
        System.out.print("Optional<String> -> ifPresent(Consumer<String>) -> void -> ");
        name.ifPresent(value -> System.out.println("printed " + value));
        System.out.println("ofNullable(null) wraps null instead of immediately causing NPE.");
        System.out.println("isEmpty() -> boolean: " + safeValue.isEmpty() + " | isPresent() -> boolean: " + safeValue.isPresent());
    }

    private static void showStreams() {
        System.out.println("\n+---------------- STREAM PIPELINE ----------------+");
        System.out.println("List<String> -> stream() -> filter/map/sorted -> terminal operation");
        System.out.println("                     intermediate       result");
        List<String> languages = List.of("Java", "JavaScript", "Java", "Kotlin", "Python", "Go", "Rust");
        System.out.println("source:   " + languages);
        System.out.println("filter:   Stream<String> -> List<String>: " + languages.stream().filter(language -> language.length() >= 5).toList());
        System.out.println("map:      Stream<String> -> List<String>: " + languages.stream().map(String::toUpperCase).toList());
        System.out.println("sorted:   Stream<String> -> List<String>: " + languages.stream().sorted().toList());
        System.out.println("distinct: Stream<String> -> List<String>: " + languages.stream().distinct().toList());
        Map<Integer, List<String>> languagesByLength = languages.stream()
                .collect(Collectors.groupingBy(String::length, TreeMap::new, Collectors.toList()));
        System.out.println("collect:  Stream<String> -> Map<Integer,List<String>>: " + languagesByLength);
        List<Integer> longNameLengths = languages.stream()
                .filter(language -> language.length() >= 5)
                .map(String::length)
                .toList();
        System.out.println("pipeline: filter(length >= 5) -> map(String::length) -> toList()");
        System.out.println("          Stream<String> -> Stream<Integer> -> List<Integer>: " + longNameLengths);
        System.out.println("filter = choose | map = transform | sorted = order | distinct = unique | collect = gather");
    }

    private static void showExceptions() {
        System.out.println("\n+---------------- EXCEPTIONS ----------------+");
        System.out.println("                 when?                 example");
        System.out.println("compile-time  [before run]      String x = 7;          compiler rejects it");
        System.out.println("checked       [compile + run]   IOException           catch/throws required");
        System.out.println("runtime       [while running]   NullPointerException  catch or fix input");
        System.out.println("error         [JVM/system]      OutOfMemoryError       usually not recoverable");
        System.out.println("try = risky code | catch = recovery | finally = cleanup");
        System.out.println("Exception path: normal code --throw--> catch handler --continue--> next statement");
        try {
            Integer.parseInt("not-a-number");
        } catch (NumberFormatException exception) {
            System.out.println("parseInt(\"not-a-number\") -> NumberFormatException -> caught safely");
        } finally {
            System.out.println("finally -> runs after the try/catch in this example");
        }
    }

    private static void showLogging() {
        System.out.println("\n+---------------- LOGGING / SLF4J ----------------+");
        System.out.println("Application -> SLF4J API -> Logback backend -> console/file");
        System.out.println("INFO   normal progress:  log.info(\"Found {} results\", count)");
        System.out.println("WARN   recoverable risk: log.warn(\"Cache is empty\")");
        System.out.println("ERROR  failed operation:  log.error(\"Search failed\", exception)");
        System.out.println("DEBUG  developer detail:   log.debug(\"Query = {}\", query)");
        System.out.println("SLF4J lets code use one logging API while the backend handles formatting/output.");
        System.out.println("These are printed call examples; this lesson does not emit WARN or ERROR log events.");
    }

    private static void showCollections() {
        System.out.println("\n+---------------- COLLECTIONS ----------------+");
        System.out.println("             order?  duplicates?  lookup");
        System.out.println("List<T>       yes       yes        index");
        System.out.println("Set<T>        no*       no         contains");
        System.out.println("Map<K,V>      keys      keys no     get(key)");
        System.out.println("Queue<T>      waiting   yes         FIFO");
        List<String> list = List.of("Java", "Java", "Python");
        Set<String> set = new LinkedHashSet<>(list);
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("Java", 4);
        map.put("Python", 6);
        Queue<String> queue = new ArrayDeque<>();
        queue.add("first task");
        queue.add("second task");
        System.out.println("List<String>: " + list + " | get(0) -> " + list.get(0));
        System.out.println("Set<String>:  " + set + " | duplicate Java not stored");
        System.out.println("Map<String,Integer>: " + map + " | get(Java) -> " + map.get("Java"));
        System.out.println("Queue<String>: " + queue + " | poll() -> " + queue.poll() + " | remaining -> " + queue);
        System.out.println("* This LinkedHashSet preserves insertion order; HashSet does not promise one.");
    }

    private static void showEnums() {
        System.out.println("\n+---------------- ENUMS ----------------+");
        System.out.println("Use an enum when a value must be one of a fixed set of choices:");
        System.out.println("enum Status {");
        System.out.println("    PENDING(\"Waiting for approval\"), ACTIVE(\"Allowed to operate\"),");
        System.out.println("    SUSPENDED(\"Temporarily blocked\");");
        System.out.println("    // constructor stores a description; description() returns String");
        System.out.println("}");
        System.out.println("Enum constants are Status objects, not arbitrary strings or booleans.");

        // Enum example 1: use a named constant instead of a magic string.
        Status currentStatus = Status.ACTIVE;
        System.out.println("1. Status currentStatus = Status.ACTIVE;");
        System.out.println("   value -> " + currentStatus + " | use case -> account is allowed to operate");

        // Enum example 2: values() returns every constant declared in the enum.
        System.out.println("2. Status.values() -> Status[] -> " + List.of(Status.values()));

        // Enum example 3: valueOf() converts matching text into an enum constant.
        // The text must match exactly, including capitalization.
        Status statusFromText = Status.valueOf("SUSPENDED");
        System.out.println("3. Status.valueOf(String) -> Status -> " + statusFromText);
        System.out.println("   use case -> convert trusted config text into a type-safe status");

        // Enum example 4: enums can have their own fields and methods.
        System.out.println("4. currentStatus.description() -> String -> " + currentStatus.description());

        // Enum example 5: switch expressions can return a value for an enum.
        String message = switch (currentStatus) {
            case PENDING -> "Waiting for approval.";
            case ACTIVE -> "Account can be used.";
            case SUSPENDED -> "Account is temporarily blocked.";
        };
        System.out.println("5. switch(Status) -> String -> " + message);
        System.out.println("   use case -> choose behavior for each allowed status");

        EnumSet<Status> activeStatuses = EnumSet.of(Status.PENDING, Status.ACTIVE);
        System.out.println("6. EnumSet<Status> -> unique enum values -> " + activeStatuses);
        System.out.println("   use case -> define a group of statuses that need the same treatment");
    }

    private static void showRecords() {
        System.out.println("\n+---------------- RECORDS ----------------+");
        System.out.println("Use a record for a small immutable data object, such as an API response:");
        System.out.println("record Person(String name, int age) { }");
        System.out.println("// Java generates the constructor, name(), age(), toString(), equals(), hashCode()");
        System.out.println("// The actual nested Person record also defines greeting().");

        // Record example 1: create a record using its generated constructor.
        Person firstPerson = new Person("Ada", 36);
        Person secondPerson = new Person("Ada", 36);
        System.out.println("1. Person person = new Person(\"Ada\", 36);");
        System.out.println("   object -> " + firstPerson + " | use case -> carry user data without boilerplate");

        // Record example 2: access record components with name() and age(), not getName() or getAge().
        System.out.println("2. name() -> String, age() -> int -> " + firstPerson.name() + ", " + firstPerson.age());
        System.out.println("   usage -> person.name(), person.age()  // records do not use getName()");

        // Record example 3: records compare their component values automatically.
        System.out.println("3. equals(Person) -> boolean -> " + firstPerson.equals(secondPerson));
        System.out.println("   two records with the same component values compare equal");

        // Record example 4: records automatically provide a useful toString().
        System.out.println("4. toString() -> String -> " + firstPerson);
        System.out.println("   useful for console output, debugging, and simple data transfer");

        // Record example 5: a record can still have custom methods.
        System.out.println("5. greeting() -> String -> " + firstPerson.greeting());
        System.out.println("   records are concise, but they can still contain behavior related to their data");
    }

    private static void showLambdas() {
        System.out.println("\n+---------------- LAMBDAS ----------------+");
        System.out.println("lambda: (input) -> output/action | functional interface = one abstract method");
        System.out.println("Block form: () -> { statement1; statement2; } | expression form: () -> value");

        // Lambda example 1: Runnable has run() -> void and accepts no input.
        Runnable showMessage = () -> {
            System.out.println("   block lambda ran two statements");
            System.out.println("   Runnable.run() returns void");
        };
        System.out.println("1. Runnable = () -> { ... }:");
        showMessage.run();

        // Lambda example 2: Supplier<T> has get() -> T and accepts no input.
        Supplier<String> createMessage = () -> {
            String prefix = "Supplier result: ";
            return prefix + "a String";
        };
        System.out.println("2. Supplier<String>.get() -> String -> " + createMessage.get());

        // Lambda example 3: Predicate<T> accepts a value and returns true or false.
        Predicate<Integer> isEven = number -> number % 2 == 0;
        System.out.println("3. Predicate<Integer>.test(int) -> boolean -> " + isEven.test(8));

        // Lambda example 4: Function<T, R> accepts one type and returns another type.
        Function<String, Integer> stringLength = text -> text.length();
        System.out.println("4. Function<String,Integer>.apply(String) -> Integer -> " + stringLength.apply("Java"));

        // Lambda example 5: Consumer<T> accepts a value and performs an action without returning one.
        Consumer<String> printGreeting = text -> System.out.println("   Hello, " + text + "!");
        System.out.print("5. Consumer<String>.accept(String) -> void -> ");
        printGreeting.accept("friends");

        // Lambda example 6: transform an Integer using a one-parameter lambda.
        Function<Integer, Integer> square = number -> number * number;
        System.out.println("6. Function<Integer,Integer> square -> Integer -> " + square.apply(5));

        // Lambda example 7: this comparator has two parameters and is passed to List.sort().
        List<String> names = new ArrayList<>(List.of("Zoe", "Ada", "Mia"));
        names.sort((left, right) -> left.compareTo(right));
        System.out.println("7. Comparator<String> (left, right) -> int; sort mutates list order -> " + names);

        // Lambda example 8: a lambda can throw an exception declared by its functional interface.
        ThrowingAction riskyAction = () -> {
            System.out.println("8. Throwing lambda started...");
            throw new Exception("Something went wrong inside the lambda");
        };
        System.out.println("@FunctionalInterface interface ThrowingAction { void run() throws Exception; }");
        try {
            riskyAction.run();
        } catch (Exception exception) {
            System.out.println("   catch(Exception) -> " + exception.getMessage());
            System.out.println("   The exception was handled, so the application can continue.");
        }
    }

    private static void showTernary() {
        System.out.println("\n+---------------- TERNARY ----------------+");
        System.out.println("condition ? valueIfTrue : valueIfFalse  -> returns one value");

        int score = 82;
        String result = score >= 60 ? "Pass" : "Fail";
        System.out.println("1. score >= 60 ? Pass : Fail -> String -> " + result);

        boolean loggedIn = true;
        String greeting = loggedIn ? "Welcome back" : "Please log in";
        System.out.println("2. loggedIn ? Welcome : Login -> String -> " + greeting);

        int age = 20;
        String access = age >= 18 ? "Adult access" : "Minor access";
        System.out.println("3. age >= 18 ? Adult : Minor -> String -> " + access);
    }

    private static void showTraditionalVsModern() {
        System.out.println("\n========== BEFORE / AFTER: CHOOSE THE CLEARER JAVA TOOL ==========");
        compareLoopAndStream();
        compareAnonymousClassAndLambda();
        compareClassAndRecord();
        compareNullCheckAndOptional();
        compareIterationStyles();
    }

    private static void compareLoopAndStream() {
        System.out.println("\n[1] LOOP vs STREAM: filter long names, then uppercase");
        List<String> names = List.of("Ada", "Clara", "Christopher");
        List<String> loopResult = new ArrayList<>();
        for (String name : names) {
            if (name.length() > 3) {
                loopResult.add(name.toUpperCase());
            }
        }
        List<String> streamResult = names.stream()
                .filter(name -> name.length() > 3)
                .map(String::toUpperCase)
                .toList();
        System.out.println("input List<String> -> " + names);
        System.out.println("before: for + if + add -> List<String> -> " + loopResult);
        System.out.println("after:  stream().filter(...).map(...).toList() -> List<String> -> " + streamResult);
        System.out.println("same values? boolean -> " + loopResult.equals(streamResult));
        System.out.println("Loop: easy break/mutation | Stream: clear pipeline; toList() result is unmodifiable.");
    }

    private static void compareAnonymousClassAndLambda() {
        System.out.println("\n[2] ANONYMOUS CLASS vs LAMBDA: implement Runnable.run() -> void");
        Runnable oldAction = new Runnable() {
            @Override
            public void run() {
                System.out.println("   anonymous run() printed");
            }
        };
        Runnable lambdaAction = () -> {
            System.out.println("   lambda run() printed");
        };
        System.out.println("before: new Runnable() { public void run() { ... } }");
        System.out.println("after:  () -> { ... }  // target type is Runnable");
        System.out.println("Assignment stores behavior; neither body ran until run() is called:");
        oldAction.run();
        lambdaAction.run();
        System.out.println("Lambda: concise one-method behavior | Named/anonymous class: more room for structure.");
    }

    private static void compareClassAndRecord() {
        System.out.println("\n[3] CLASS vs RECORD: two separate objects with the same data");
        LegacyPerson oldFirst = new LegacyPerson("Ada", 36);
        LegacyPerson oldSecond = new LegacyPerson("Ada", 36);
        Person recordFirst = new Person("Ada", 36);
        Person recordSecond = new Person("Ada", 36);
        System.out.println("before: new LegacyPerson(\"Ada\", 36) -> name() String "
                + oldFirst.name() + ", age() int " + oldFirst.age());
        System.out.println("after:  new Person(\"Ada\", 36) -> name() String "
                + recordFirst.name() + ", age() int " + recordFirst.age());
        System.out.println("LegacyPerson.equals(second) -> boolean " + oldFirst.equals(oldSecond)
                + " (Object identity: no override)");
        System.out.println("Person.equals(second) -> boolean " + recordFirst.equals(recordSecond)
                + " (record compares components)");
        System.out.println("Record: value data with generated methods | Class: choose custom identity or mutation.");
    }

    private static void compareNullCheckAndOptional() {
        System.out.println("\n[4] NULL CHECK vs OPTIONAL: missing String with a fallback");
        String possibleName = null;
        String oldResult = possibleName == null ? "Guest" : possibleName.toUpperCase();
        Optional<String> maybeName = Optional.ofNullable(possibleName);
        String optionalResult = maybeName.map(String::toUpperCase).orElse("Guest");
        System.out.println("input String reference -> null");
        System.out.println("before: null check + ternary -> String -> " + oldResult);
        System.out.println("after:  ofNullable(null) -> Optional<String> -> " + maybeName);
        System.out.println("        map(...).orElse(\"Guest\") -> String -> " + optionalResult);
        System.out.println("Optional.empty is not false; isEmpty() -> boolean -> " + maybeName.isEmpty());
        System.out.println("Null check: fine locally | Optional return type: makes absence explicit to callers.");
    }

    private static void compareIterationStyles() {
        System.out.println("\n[5] INDEXED for vs ENHANCED for vs forEach");
        List<String> steps = List.of("read", "practice");
        System.out.println("input List<String> -> " + steps);
        for (int index = 0; index < steps.size(); index++) {
            System.out.println("indexed for:  int index " + index + " -> " + steps.get(index));
        }
        for (String step : steps) {
            System.out.println("enhanced for: String step -> " + step);
        }
        steps.forEach(step -> System.out.println("forEach:      Consumer<String> -> " + step));
        System.out.println("Indexed: position | Enhanced: item and break/continue | forEach: callback, no loop break.");
        System.out.println("Enhanced for is Java 5; lambda/forEach is Java 8-era syntax.");
    }

    // Teaching-only types: they are not Spring components or FlatTire domain objects.
    private abstract static class Learner {
        private final String name;

        Learner(String name) {
            this.name = name;
        }

        final String name() {
            return name;
        }

        abstract String role();
    }

    private static final class Student extends Learner {
        private int points;

        Student(String name, int points) {
            super(name);
            this.points = points;
        }

        void addPoints(int morePoints) {
            if (morePoints <= 0) {
                throw new IllegalArgumentException("Points must be positive");
            }
            points += morePoints;
        }

        int points() {
            return points;
        }

        @Override
        String role() {
            return "Student";
        }
    }

    private record StudentDto(String name, int points) {
    }

    // Teaching-only wire shapes. These are not FlatTire endpoints or persistence entities.
    public record TeachingStudentRequest(String name, int points) {
    }

    public record TeachingStudentResponse(long id, String name, int points) {
    }

    private static class VisibilityExample {
        private static final String COURSE = "Java";
        private final String name;

        VisibilityExample(String name) {
            this.name = name;
        }

        public String publicName() {
            return name;
        }

        protected String role() {
            return "Learner";
        }

        String packageHint() {
            return "same-package access";
        }

        public static String course() {
            return COURSE;
        }
    }

    private static final class VisibilityChild extends VisibilityExample {
        VisibilityChild(String name) {
            super(name);
        }

        @Override
        protected String role() {
            return "Student (using " + publicName() + ")";
        }
    }

    private interface GreetingFormatter {
        String format(StudentDto student);
    }

    private static final class FormalGreeting implements GreetingFormatter {
        @Override
        public String format(StudentDto student) {
            return "Good day, " + student.name() + ".";
        }
    }

    private static final class CasualGreeting implements GreetingFormatter {
        @Override
        public String format(StudentDto student) {
            return "Hey, " + student.name() + "!";
        }
    }

    private enum Status {
        PENDING("Waiting for approval"),
        ACTIVE("Allowed to operate"),
        SUSPENDED("Temporarily blocked");

        private final String description;

        Status(String description) {
            this.description = description;
        }

        private String description() {
            return description;
        }
    }

    private record Person(String name, int age) {

        private String greeting() {
            return "Hello, my name is " + name + ".";
        }
    }

    private static final class LegacyPerson {
        private final String name;
        private final int age;

        LegacyPerson(String name, int age) {
            this.name = name;
            this.age = age;
        }

        String name() {
            return name;
        }

        int age() {
            return age;
        }
    }

    @FunctionalInterface
    private interface ThrowingAction {

        void run() throws Exception;
    }

}
