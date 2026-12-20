# The Little Learner, in Clojure

Working through *The Little Learner* (Friedman & Mendhekar) by hand, in Clojure instead of Racket.

## Layout

```
notes.md                      prose notes, one section per chapter
src/little_learner/
  chNN_<slug>.clj             exercises for chapter NN (scratch work, drafts, same-as charts)
  toys.clj                    final definitions, required by later chapters
test/little_learner/
  chNN_<slug>_test.clj        tests for a chapter, added once its exercises are done
```

Namespaces follow the file names: `src/little_learner/ch01_lines.clj` is `little-learner.ch01-lines`.
Interludes get `interlude_N_<slug>.clj`.

## Running

```sh
clj                 # REPL
clojure -X:test     # run tests
```
