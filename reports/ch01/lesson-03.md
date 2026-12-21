# Lesson 3

If we write a higher-order function that takes its parameters as separate arguments, then we have to know in advance how many parameters there will be. And even if we use variable arguments in some programming languages, it makes more sense to represent the parameters as a data type that can vary. So, we bundle all of our parameters into one variable, θ, and every model takes θ as one argument. That way, the search code (the code that picks a function from the defined function family by searching the space of possible params) doesn't need to know the shape of the model (how many params it has). It can just search params one at a time.

In the original Racket implementation, θ is a list and we reach in with `ref`. In Clojure, we use a vector `[w b]`. We can destructure this vector, or use `(nth 0 0)` or `(θ 0)`. Clojure lets us use θ as a symbol name.

## Exercises

### Exercise 1


```clojure
(defn line [x]
  (fn [θ]
    (let [[w b] θ]
      (+ (* w x) b))))

(defn line [x]
  (fn [θ]
    (+ (* (nth θ 0) x) (nth θ 1))))
```


### Exercise 2


```clojure
((line 7.3) [1.0 0.0])
((fn [θ] (+ (* (nth θ 0) 7.3) (nth 1 θ))) [1.0 0.0])
(fn [θ] (+ (* (nth [1.0 0.0] 0) 7.3) (nth [1.0 0.0] 1)))
(+ (* 1.0 7.3) 0.0)
(+ 7.3 0.0)
7.3
```


### Exercise 3


```clojure
(2.1 1.05 4.2 3.1500000000000004)
(map - line-ys [2.1 1.05 4.2 3.1500000000000004])
=> (-0.30000000000000004 0.1499999999999999 0.0 0.14999999999999947)
```


## Teach-back

θ in this context is the list of *all* the parameters, not just a single one. It behooves us to bundle all the parameters into one value because then the search function no longer needs to know the shape of the model; it can just treat θ as an opaque value, look at the outputs it gets for θ, and repeat. It never has to look inside θ.

`line` assumes that θ has w first and b second, and anything after that is ignored. Anything that builds and/or updates θ has to agree that those first two values are gonna be w and b.

---

## Grader's notes

Result: **passed** (second round; the teach-back and exercises 2 and 3 above are the amended versions).

- **Exercise 2, line 2:** `(nth 1 θ)` should be `(nth θ 1)`. `nth` takes the collection first, then the index.
- **Exercise 2, line 3:** the `(fn [θ] …)` wrapper goes away once θ is substituted. The line should be `(+ (* (nth [1.0 0.0] 0) 7.3) (nth [1.0 0.0] 1))`.
- **Intro, "search params one at a time":** superseded by the amended teach-back. The search treats θ as one opaque value and produces a whole new θ each step; in chapter 4, every parameter changes at once.
- **Intro, `(nth 0 0)`:** should be `(nth θ 0)`.
