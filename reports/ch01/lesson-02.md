# Lesson 2

This lesson is about open data sets and fitting a line by eye. A data set is a set of inputs paired with observed outputs. Those outputs are produced by a rule from a family that we picked. Learning means choosing members of that family of rules that produce outputs close enough (within some tolerance) to the outputs we want. The reason we do close-enough rather than exact is that real data is intrinsically noisy, so precision would be false here.

## Exercises

### Exercise 1


```clojure
(def line-xs  [2.0 1.0 4.0 3.0])
(def line-ys  [1.8 1.2 4.2 3.3])
```


### Exercise 2

Guessing:

```clojure
(defn line [x]
  (fn [w b]
    (+ (* w x) b)))

(map #((line %) 1.2 -1.0) line-xs)
=> (1.4 0.19999999999999996 3.8 2.5999999999999996)
```


### Exercise 3
Way off, but it's a guess.

```clojure
(line 7)
=> 7.4
```


## Teach-back
A data set is a set of inputs paired with observed outputs. The xs and ys are kept in step by index so that we know which input produced which output. This, in turn, is important because we want get closer to the correct output for a given input, which necessitates tracking them.

Learning means selecting a rule from the space (or family) of rules that gives the right output, or close enough to one. Because the rule family is fixed, choosing a rule means finding the right parameters (θ = [w b], a weight and bias is a θ is a parameter) to fit the data.

---

## Grader's notes

Result: **passed**.

- **Exercise 3:** `(line 7)` on its own returns a function, not 7.4. The call that gives 7.4 is `((line 7) 1.2 -1.0)`: x first, then the parameters.
- **The θ sentence:** w and b are each a **parameter**; θ is the **collection of all the parameters**. Lesson 3 builds on that difference.
