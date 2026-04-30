# mini-di
Project to self-study backend topics

# Current state
Current state of the project explains foundations of DI. It allows user to register multiple concrete classes,
annotate constructors to inform the container that dependencies should be resolved by it automatically.
Container is able to traverse through transitive dependencies while protecting itself against cyclic dependencies.
The project allowed me to study reflection API as well as TDD approach.

## Thread-safety
At the beginning Container was not thread-safe so multiple instances of singleton could theoretically be created.
It was proved with ConcurrentContainerTest. I passed special implementation of Map, that blocks on get() before returning value.
Then i spawned multiple virtual threads. They all hit empty cache and created a new instance.
My solution was to use ConcurrentHashMap with computeIfAbsent. ConcurrentHashMap guarantees that the mapping
function is invoked at most once per key, making the check-and-create operation atomic.
Test was refactored to now track number of instantiations through ClassWithInstanceCounter.
This class uses static, atomic counter incremented each time a constructor is called.

# What is lacking compared to ent
Enterprise containers like Spring goes much further:
* have bean factories and postprocessors, 
* they are not tied to concrete classes,
* they have conflict resolution strategies.
