# Interlude I, Lesson 2

Take a function that operates on functions of a given rank `r`. Call that function `f`. Call `ext-f` the function such that, for any tensor of rank > `r`, `ext-f` descends into that tensor until `f` can be applied to tensors of the correct rank. The rank of tensor that `f`takes, `r`, is the stopping rank for `ext-f`.

The Law of Sum states that, for any tensor `t` of rank `r`, the rank of `(sum t)` is `(- r 1)`.  This happens because the tensors at the "bottom" (the penultimate nodes) become leaf nodes of rank 0.

If you build a function out of extended functions, and every argument that function takes gets passed to the extended functions (assuming they're arguments those functions are supposed to take), then that larger function is also extended.

## Exercises

### Exercise 1


```clojure
(defn sum1 [tensor]
  (loop [remaining tensor
         total 0]
    (if (empty? remaining)
      total
      (recur (rest remaining) (+ total (first remaining))))))
```


```clojure
(defn sum1 [tensor] (reduce + tensor))
```


### Exercise 2


```clojure
(defn sum [tensor]
  (if (sequential? (first tensor))
    (mapv sum tensor)
    (sum1 tensor)))
```


### Exercise 3

* rank 2, [2 3]
* rank 3, [2 3 4]
* rank 1, [2]


### Exercise 4


```clojure
(defn ext1 [stopping-rank operation]
  (fn ext1-op [tensor]
    (if (= (rank tensor) stopping-rank)
      (operation tensor)
      (mapv ext1-op tensor))))
```

```clojure
(def tsqrt (ext1 0 Math/sqrt))
(def sum (ext1 1 sum1))
```


### Exercise 5

I predict that `((line [2 7 5 11]) [4 6])` throws an error because it's trying to multiply the whole vector instead of a single scalar and it can't do that.


```clojure
(defn line [x]
  (fn [θ]
    (let [[w b] θ]
      (t+ (t* w x) b))))

(line [2 7 5 11] [4 6])
;; ⇒ (fn [θ] (let [[w b] θ] (t+ (t* w [2 7 5 11]) b))) [4 6])
;; ⇒ (t+ (t* 4 [2 7 5 11]) 6)
;; ⇒ (t+ [8 28 20 44] 6)
;; ⇒ [14 34 26 50] 
```


## Teach-back

1. `sum` stops at tensors^1 because the point of the function is to take a whole tensor and collapse it into one value by addition. If it kept descending, it would leave the tensor the same because `(sum k)` is `k` for any scalar `k`.
2. Because when you collapse a tensor by addition, you reduce it to a scalar. So the rightmost member of the shape is deleted and the rank decreases.
3. Because `t+` and `t*` have their recursion built-in.

---

## Grader's notes

Result: **passed**. The loop `sum1` and the hand-written `sum` are earlier steps; the `reduce` `sum1`, `ext1`, the `ext1` versions of `tsqrt` and `sum`, and the `t+`/`t*` `line` are the live definitions.

Checks, run against the live definitions (all pass):

```clojure
(sum1 [10.0 12.0 14.0])               ;=> 36.0 (both versions)
(sum [[1 2] [3 4]])                   ;=> [3 7]
(sum [[[1 2] [3 4]] [[5 6] [7 8]]])   ;=> [[3 7] [11 15]]
(tsqrt [[49 81 16] [64 25 36]])       ;=> [[7.0 9.0 4.0] [8.0 5.0 6.0]]
((line 7.3) [1.0 0.0])                ;=> 7.3
((line [2 7 5 11]) [4 6])             ;=> [14 34 26 50]
((line [[2 7] [5 11]]) [4 6])         ;=> [[14 34] [26 50]]
```

The prediction holds: the chapter 1 `line` throws a `ClassCastException` on `((line [2 7 5 11]) [4 6])`. `(ext1 0 Math/sqrt)` works because the repo uses Clojure 1.12.8, which allows a Java method as a value.

- **Exercise 5 chart:** the call needs another pair of parentheses, `((line [2 7 5 11]) [4 6])`, and the second line is missing the same opening one. Two descent lines were skipped: `(t+ [(* 4 2) (* 4 7) (* 4 5) (* 4 11)] 6)` and `[(+ 8 6) (+ 28 6) (+ 20 6) (+ 44 6)]`.
- **Intro:** "operates on functions of a given rank" should be "tensors of a given rank".
- **Intro:** `ext-f` also works at exactly rank `r`, where it applies `f` right away.
- **Intro:** the Law of Sum needs r > 0, and `r` is used both for the stopping rank and for the rank of `t`.
- **Intro:** the condition on arguments is a careful one. `line` is extended in x, which goes straight into `t*`, but not in θ, which is split into w and b first.
- **Teach-back 1** is right. In practice `sum` throws on a bare scalar.
- **Teach-back 2** is right. To be exact, each innermost tensor¹ collapses to a scalar, not the whole tensor.
