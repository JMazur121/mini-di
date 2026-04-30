# mini-di
Project to self-study backend topics

# Current state
Current state of the project explains foundations of DI. It allows user to register multiple concrete classes,
annotate constructors to inform the container that dependencies should be resolved by it automatically.
Container is able to traverse through transitive dependencies while protecting itself against cyclic dependencies.
The project allowed me to study reflection API as well as TDD approach.

# What is lacking compared to ent
Enterprise containers like Spring goes much further:
* they can handle thread safety,
* have bean factories and postprocessors, 
* they are not tied to concrete classes,
* they have conflict resolution strategies.
