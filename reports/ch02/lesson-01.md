# Chapter 2, Lesson 1

A scalar is a number. A box of them is a tensor of rank 1. A box of tensors of rank 1 is a tensor of rank 2. More generally, a box of tensors of rank `n` is a tensor of rank `n+1`.  Every element of a tensor must have the same shape; tensors that do not follow this rule are called "ragged tensors" and are not allowed here. We can read off the rank of a tensor by counting the number of left-brackets `[` before the first scalar. 

Clojure vectors already look like tensors. So we can represent tensors, for now, as a nested vector and a scalar as a number. The text uses `t|i` for what we'll do with `(nth t i)` or `(t i)` and `tlen` for what we'll do with `count`. Later on, we'll use a real tensor library for speed, but the ideas will be the same.

## Exercises

### Exercise 1


```clojure
(defn scalar? [x] (number? x))
```


### Exercise 2


```clojure
(defn rank [tensor]
  (loop [remaining tensor
            rank 0]
    (if  (sequential? remaining)
      (recur (first remaining) (inc rank))
      rank)))
```


### Exercise 3

Predictions:

* 9 ⇒ 0
* [8] ⇒ 1
* [[[[8]]]] ⇒ 4
* [[[5] [6] [7]] [[8] [9] [0]]] ⇒ 3
* [[[8 9] [4 7]]] ⇒ 3


Results of running:


```clojure
user=> (map rank [9, [8], [[[[8]]]], [[[5] [6] [7]] [[8] [9] [0]]], [[[8 9] [4 7]]]])
(0 1 4 3 3)
```


Success!

### Exercise 4

Rank returns 2 because it goes depth-first and follows the head all the way to the bottom of the very first list. It's equivalent to counting left brackets and then stopping without verifying that the tensor is not ragged.

## Teach-back

A scalar is a number, a tensor^1 is a list of scalars, and a tensor^2 is a list of tensors^1. Every element must have the same shape because in ML, we use tensor operations. The tensor operations defined in mathematics assume regular tensors not ragged ones. If we tried to use ragged tensors, all the tensor operations we use wouldn't work right. `rank` only needs to look at element 0 because all tensors can be assumed to be regular (all elements thereof have the same shape).

A scalar is a tensor^0 due to the recursive definition of rank. By definition, every tensor of rank `n+1` is made up of identical tensors of rank `n`. Tensors^1 are made of scalars, so scalars have to be tensors.

---

## Grader's notes

Result: **passed** (second round; the answers on why shapes must match and why a scalar is a tensor⁰ are the amended versions).

- **"Identical tensors of rank `n`"** should be "tensors of rank `n` with the same shape". The elements can hold different numbers; only their shapes must match.
- **The conclusion** should be "scalars must be tensors⁰": a tensor¹ is a tensorⁿ⁺¹ with n + 1 = 1, so its elements are tensorsⁿ with n = 0.
- **Exercise 1:** `(def scalar? number?)` is an equivalent shorter form.
- **Exercise 2:** `loop`/`recur` isn't the book's wrapped recursion, but it's the same idea (go down through element 0, add 1), and `recur` doesn't grow the stack. Accepted.
