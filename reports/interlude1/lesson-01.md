# Interlude I, Lesson 1

The general principle here is that operations like `sqrt` and `+` are defined on scalars. An operation is extended if it works on tensors. We extend operations by making them *descend*. When an operation *descends* into a tensor, it takes all of that tensor's elements as arguments instead of the tensor itself.  For a binary function, we make it descend by giving it two tensors and then applying it pairwise to all of their scalars iff they are of the same rank. If the tensors have different ranks, then we descend only into the higher-ranked one and pair off its elements repeatedly with the whole lower-ranked tensor. Conversely, we may think of this as creating n copies of the lower-ranked tensor, where n is the length of the incoming layer of the higher-ranked tensor, and operating pairwise on elements of that layer with those copied tensors.

In the case of unary functions, the function simply descends into its argument until it hits the scalars and operates on them one at a time.

## Exercises

### Exercise 1


```clojure
(+ [6 9 1] [[4 3 8] [7 4 7]])
[(+ [6 9 1] [4 3 8]) (+ [6 9 1] [7 4 7])]
[[10 12 9] [13 13 8]]
```


```clojure
(* [[4 6 5] [6 9 7]] 3)
[(* 3 [4 6 5]) (* 3 [ 6 9 7])]
[[(* 3 4) (* 3 6) (* 3 5)] [(* 3 6) (* 3 9) (*3 7)]]
[[12 18 15] [18 27 21]]
```


### Exercise 2


```clojure
(defn tsqrt [tensor]
    (if (sequential? tensor)
      (mapv tsqrt tensor)
      (Math/sqrt tensor)))
```


### Exercise 3

You stop and use the ordinary `+` when both operands are scalars. You descend into both tensors when they are the same rank (both have shapes of the same length). If they are different ranks, descend into the larger one and call `t+` on each element one rank down along with the smaller. This is recursive, so if the operands still aren't the same rank, descend into the larger again.


```clojure
(defn t+ [lhs rhs]
  (let [l-rank (rank lhs) r-rank (rank rhs)]
    (cond
      (= l-rank r-rank 0) (+ lhs rhs)
      (= l-rank r-rank) (mapv t+ lhs rhs)
      (< l-rank r-rank) (mapv (fn [r-deeper] (t+ lhs r-deeper)) rhs)
      (> l-rank r-rank) (mapv (fn [l-deeper] (t+ l-deeper rhs)) lhs))))
```


### Exercise 4

First pass:

```clojure
(defn t* [lhs rhs]
  (let [l-rank (rank lhs) r-rank (rank rhs)]
    (cond
      (= l-rank r-rank 0) (* lhs rhs)
      (= l-rank r-rank) (mapv t* lhs rhs)
      (< l-rank r-rank) (mapv (fn [r-deeper] (t* lhs r-deeper)) rhs)
      (> l-rank r-rank) (mapv (fn [l-deeper] (t* l-deeper rhs)) lhs))))
```


Final:

```clojure
(defn ext2 [operation]
  (fn extended [lhs rhs]
    (let [l-rank (rank lhs) r-rank (rank rhs)]
      (cond
        (= l-rank r-rank 0) (operation lhs rhs)
        (= l-rank r-rank) (mapv extended lhs rhs)
        (< l-rank r-rank) (mapv (fn [r-deeper] (extended lhs r-deeper)) rhs)
        (> l-rank r-rank) (mapv (fn [l-deeper] (extended l-deeper rhs)) lhs)))))

(def t+ (ext2 +))
(def t* (ext2 *))
(def t- (ext2 -))
```


### Exercise 5

1. It *should* error out because the tensors must have the same length
2. Clojure pairs off the first two because we're using `mapv`, which walks a list and stops at the end of the shorter one.
3. This result, by far, because it lets you pass bad input

## Teach-back

1. Extending a function means having to work on any two appropriately-shaped tensors.
2. We descend into the higher-ranked tensor because we need to pare down its rank until it matches the lower one so we. can operate on their elements pairwise
3. Two tensors of the same rank must also have the same shape because, if their shape is *not* the same, then we cannot operate pairwise on them at every layer.

---

## Grader's notes

Result: **passed**. Earlier attempts at exercises 1–4 were superseded by the versions above.

Checks, run against the final `ext2` definitions (all pass):

```clojure
(tsqrt [[49 81 16] [64 25 36]])     ;=> [[7.0 9.0 4.0] [8.0 5.0 6.0]]
(t+ 1 1)                            ;=> 2
(t+ [5 6 7] [2 0 1])                ;=> [7 6 8]
(t+ 4 [3 6 5])                      ;=> [7 10 9]
(t+ [3 6 5] 4)                      ;=> [7 10 9]
(t+ [6 9 1] [[4 3 8] [7 4 7]])      ;=> [[10 12 9] [13 13 8]]
(t* [[4 6 5] [6 9 7]] 3)            ;=> [[12 18 15] [18 27 21]]
(t- 10 [1 2])                       ;=> [9 8]
(t- [1 2] 10)                       ;=> [-9 -8]
(t+ [1 2 3] [10 20])                ;=> [11 22]   silent truncation (exercise 5)
```

- **Exercise 1, second chart:** the arguments are swapped, `(* 3 [4 6 5])` for `(* [4 6 5] 3)`. Harmless for `*`, wrong for `-`. `(*3 7)` needs a space.
- **Exercise 5:** "same length" is right for two vectors; the general rule is "same shape".
- **Teach-back 1** leaves out what stops the descent (reaching scalars), though exercise 3 and the unary paragraph say it. "Any two tensors" also leaves out unary functions.
- **Teach-back 2** is right. The lower-ranked tensor may also have nothing to descend into, like the 4 in `(t+ 4 [3 6 5])`.
- **Intro prose:** "iff they are of the same rank" should be "the same shape".
- **Intro prose:** descending calls the function separately on each element and collects the results; it doesn't pass all the elements as arguments at once.
