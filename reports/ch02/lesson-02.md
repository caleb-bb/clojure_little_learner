# Chapter 2, Lesson 2

Rank is the depth of a tensor. Shape is the width at each level. The shape of a tensor tells you how wide it is at each level. So a tensor with shape [2, 3, 3, 5, 7] has width 2 at the first level, then each of those 2 tensors contains 3 tensors, and then at that layer, each of the 3 tensors contains 3 more, then each of THOSE 3 contain 5, and then each of those 5 contain 7. That whole tensor has rank 5 because it has 5 layers, which is the length of its shape. The **Rule of Uniform Shape** states that all elements of a tensor have the same shape, which is why we can find the rank of a tensor by looking only at its zeroth element. The **Law of Rank and Shape** states that the rank of a tensor is the length of its shape.

A **wrapped** recursive call is recursive in the same sense as we see in SICP; each call adds a stack frame in languages that are not tail-call optimized. An **accumulator-passing** function carries the running answer as an argument, and is what SICP calls an *iterative* function rather than true recursion. Scheme has tail-call optimization so a recursive call in tail position can be used to implement an accumulator-passing/iterative function. Clojure, unfortunately, is not tail-call optimized, so we have to use its `loop`/`recur` functionality.

In the book, we can `cons` onto `(list)`; in Clojure, we can `conj` onto a vector. We're representing tensors as vectors right now. Whatever library we wind up using will likely do so as well.

## Exercises

### Exercise 1


```clojure
(defn shape [tensor]
  (if (number? tensor) [] (into [(count tensor)] (shape (first tensor)))))
```


### Exercise 2


```clojure
(defn shape [tensor]
  (if (number? tensor) [] (into [(count tensor)] (shape (first tensor)))))

(shape [[1 2 3] [4 5 6]])
(into [(count [[1 2 3] [4 5 6]])] (shape (first [[1 2 3] [4 5 6]])))
(into [2] (shape [1 2 3]))
(into [2] (shape [1 2 3]))
(into [2] (into [(count [1 2 3])] (shape (first [1 2 3]))))
(into [2] (into [3] (shape 1)))
(into [2] (into [3] []))
(into [2] (into [3] []))
(into [2] [3])
[2 3]
```


For the assigned one, `shape` gives `[2 3 1]`.

### Exercise 3


```clojure
(defn shape [tensor]
  (loop [final-shape []
         remaining tensor]
    (if (sequential? remaining)
      (recur (conj final-shape (count remaining)) (first remaining))
      final-shape)))
```


### Exercise 4


```clojure
user=> (def tensors
  [9
   [8]
   [[[[8]]]]
   [[[5] [6] [7]] [[8] [9] [0]]]
   [[[8 9] [4 7]]]])
#'user/tensors
user=> (map shape tensors)
([] [1] [1 1 1 1] [2 3 1] [1 2 2])
```


```clojure
user=> (defn rank [tensor]
  (loop [remaining tensor
            rank 0]
    (if  (sequential? remaining)
      (recur (first remaining) (inc rank))
      rank)))
#'user/rank
user=> (defn shape [tensor]
  (loop [final-shape []
         remaining tensor]
    (if (sequential? remaining)
      (recur (conj final-shape (count remaining)) (first remaining))
      final-shape)))
#'user/shape
user=> (defn same? [t] (= (count (shape t)) (rank t)))
#'user/same?
user=> (map same? tensors)
(true true true true true)
```


### Exercise 5


```clojure
(defn scalars [tensor] (apply * (shape tensor)))
```


`(scalars 9)` gives 1, which is correct because 9 is one scalar.

## Teach-back

1. A scalar's shape is empty because shape applies to tensors, and the shape tells you how wide the tensor is at each layer. Importantly, a scalar is a *tensor of rank 0*. A rank 0 tensor doesn't have a shape because it has no layers. It's like a dot having no extension because a dot is 0-dimensional.
2. Because a wrapped call, by definition, is not in tail position.
3. The recrsion depth in shape is set by the rank of the tensor. It goes one stack frame deep because it only looks at the first scalar. A wrapped recursive `sum` would go a million deep to sum all million elements.

---

## Grader's notes

Result: **passed**. Earlier attempts at exercises 1–3 were superseded by the versions above.

- **Wrapped calls and tail-call optimization (prose):** a wrapped call adds a stack frame even in Scheme, because it isn't in tail position. The prose says this happens only in languages without tail-call optimization; teach-back answer 2 has it right.
- **"Whatever library we wind up using will likely do so as well":** libraries often *report* a shape as a vector, but the tensor data itself is usually one flat buffer plus a shape, as in dtype-next.
- **Exercise 2** charts `[[1 2 3] [4 5 6]]` rather than the assigned tensor. Accepted; the assigned one was answered correctly as `[2 3 1]`.
- **Exercise 4** was run with the loop version of `shape` only.
- **Teach-back 1:** a scalar does have a shape: it's `[]`, the empty one. "Doesn't have a shape" should be "has the empty shape".
- **Teach-back 3:** the recursive `shape` on a long tensor¹ has one pending call. Of the two functions, `sum` is the one that needs `recur`, since its depth grows with the number of elements.
