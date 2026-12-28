# Chapter 3, Lesson 1

A loss measures the difference between the expected outputs and the observed outputs. `l2-loss` computes this by subtracting the expected from the observed outputs,  squaring each one to avoid cancelling errors and punish larger errors, and summing the squares.

## Exercises


```clojure
(def line-xs [2.0 1.0 4.0 3.0])
(def line-ys [1.8 1.2 4.2 3.3])
```


### Exercise 1


```clojure
;; predicted ys: [0.0 0.0 0.0 0.0]
;; differences: [1.8 1.2 4.2 3.3]
;; squares: [3.25 1.44 17.64 10.89]
;; 33.22 = l2-loss
```


### Exercise 2


```clojure
(sum [4.0 -3.0 0.0 -4.0 3.0])
;; ⇒ 0.0
```


This doesn't work because it reports zero loss, which amounts to canceling errors. That's why we square: so no loss is lost. We could get a similar effect using absolute value.

`(def tsqr (ext1 0 (fn [x] (* x x)))`


### Exercise 3


```clojure
(defn l2-loss [xs ys]
  (fn [θ]
    (->> ((line xs) θ)
         (t- ys)
         tsqr
         sum)))
```


That is beautiful. I love Clojure,


### Exercise 4


```clojure
(defn l2-loss [model] ;; Once, when we choose the formula. This is the loss function.
  (fn [xs ys] ;; Once per data set. This "expectant function" wants a data set.
    (fn [θ] ;; A gajillion times during training as we home in on params. This "objective function" wants params.
      (->> ((model xs) θ)
           (t- ys)
           (tsqr)
           (sum)))))
```


### Exercise 5


```clojure
(obj [10.0 0.0])
;; => 2403.2099999999996
user> (obj [5.0 0.0])
;; => 468.21
user> (obj [3.0 0.0])
;; => 114.21000000000001
user> (obj [2.0 0.0])
;; => 27.21
user> (obj [1.5 0.0])
;; => 6.21
user> (obj [1.25 0.0])
;; => 1.3349999999999997
user> (obj [1.125 0.0])
;; => 0.3037499999999999
user> (obj [1.05125 0.0])
;; => 0.13504687499999993
```


## Teach-back

1. The loss needs to be a scalar because we need a single, measurable quantity that we can unambiguously reduce.
2. To avoid cancelling errors and punish big errors more than smal ones
3. After the first stage, it knows the model, `line`, and wants a data set. After the second, it knows the data set (`line-xs`, `line-ys` and wants parameters. After the third, it knows a set of params, `θ`.

---

## Grader's notes

Result: **passed**. Exercise 3's `l2-loss` is an earlier step; exercise 4's is the live one. Exercise 4's code is Caleb's; the comments are his, with the three names moved down one line in review.

Checks, run against the live definitions (all pass; the exercise 5 log reproduces exactly):

```clojure
(sum (tsqr [4.0 -3.0 0.0 -4.0 3.0]))                ;=> 50.0
(((l2-loss line) line-xs line-ys) [0.0 0.0])        ;=> 33.21
(((l2-loss line) line-xs line-ys) [1.0 0.0])        ;=> 0.2099999999999999
(((l2-loss line) line-xs line-ys) [1.05125 0.0])    ;=> 0.13504687499999993
```

- **Exercise 1:** 1.8² is 3.24, not 3.25, so the loss is 33.21, not 33.22.
- **Exercise 2:** absolute value would also stop the cancelling. Squaring punishes big misses more and gives a smooth curve, with no corner at zero.
- **`tsqr`** is missing one closing parenthesis at the end.
- **Exercise 5:** the best possible line for this data is θ = [1.05 0.0], with a loss of 0.135, so 1.05125 is almost exactly at the bottom. The loss can't reach 0 because the points aren't exactly on a line. The change in loss per unit of weight shrinks along the log (387, 177, 87, 42, 19.5, 8.25), which leads into Lesson 2.
- **Teach-back 3** doesn't say why θ comes last, but the exercise 4 comment does: it changes on every step of training while the model and the data stay fixed. After the third stage the result is a scalar.
- **Intro:** "predicted" is clearer than "expected" for the model's outputs, since "expected" often means the correct answer.
