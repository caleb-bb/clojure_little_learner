(ns little-learner.ch01-lines
  "Chapter 1: The Lines Sleep Tonight.")

;; Lesson 1 (frames 1-16): lines as parameterized functions.

;; Exercise 1: the book's first draft of `line` (frame 9).
(comment
  (def line
    (fn [x]
      (fn [w b]
        (let [y (+ (* w x) b)]
          y)))))

;; Exercise 2: `line` without the `let`.
;; The `let` is pointless because we don't need to bind `y` to a value and
;; then return it. We can just return the result of the expression.
;; `defn` also saves binding an `fn` to a name by hand.
;; (Superseded by the θ version in Lesson 3 below.)
(comment
  (defn line [x]
    (fn [w b]
      (+ (* w x) b))))

(comment
  ;; Exercise 3: (line 8) returns a parameterized function that wants w and b,
  ;; with x = 8 partially applied, held in a closure.
  (line 8)

  ;; Exercise 4: same-as chart for ((line 8) 4 6).
  ;; 1. ((line 8) 4 6)
  ;; 2. ((fn [w b] (+ (* w 8) b)) 4 6)
  ;; 3. (+ (* 4 8) 6)
  ;; 4. (+ 32 6)
  ;; 5. 38
  ((line 8) 4 6)

  ;; Exercise 5: the function is written so that we can feed the argument in
  ;; and get a parameterized function back, which we can then use to search.
  ;; x is known up front, from the data; w and b are unknown and will be
  ;; filled in again and again during the search (frame 10).
  )

;; Lesson 2 (frames 17-23): data sets and fitting by eye.
;; Full report: reports/ch01/lesson-02.md

;; Exercise 1: the data set.
(def line-xs  [2.0 1.0 4.0 3.0])
(def line-ys  [1.8 1.2 4.2 3.3])

(comment
  ;; Exercise 2: guessing w = 1.2, b = -1.0.
  ;; (`line` is the same definition as in Lesson 1, exercise 2.)
  (defn line [x]
    (fn [w b]
      (+ (* w x) b)))

  (map #((line %) 1.2 -1.0) line-xs)
  ;; => (1.4 0.19999999999999996 3.8 2.5999999999999996)

  ;; Exercise 3: Way off, but it's a guess.
  (line 7)
  ;; => 7.4
  ;; Grader's note: (line 7) on its own returns a function, not 7.4.
  ;; The call that gives 7.4 is ((line 7) 1.2 -1.0): x first, then the parameters.
  )

;; Lesson 3 (frames 24-32): θ as the parameter set.
;; Full report: reports/ch01/lesson-03.md

;; Exercise 1: the inner function takes one argument, θ.
;; Destructuring version (the live definition):
(defn line [x]
  (fn [θ]
    (let [[w b] θ]
      (+ (* w x) b))))

(comment
  ;; Indexing version:
  (defn line [x]
    (fn [θ]
      (+ (* (nth θ 0) x) (nth θ 1))))

  ;; Exercise 2: same-as chart.
  ((line 7.3) [1.0 0.0])
  ((fn [θ] (+ (* (nth θ 0) 7.3) (nth 1 θ))) [1.0 0.0])
  (fn [θ] (+ (* (nth [1.0 0.0] 0) 7.3) (nth [1.0 0.0] 1)))
  (+ (* 1.0 7.3) 0.0)
  (+ 7.3 0.0)
  7.3
  ;; Grader's notes: in line 2, (nth 1 θ) should be (nth θ 1); nth takes the
  ;; collection first. In line 3, the (fn [θ] ...) wrapper goes away once θ
  ;; is substituted: (+ (* (nth [1.0 0.0] 0) 7.3) (nth [1.0 0.0] 1)).

  ;; Exercise 3: θ = [1.05 0.0] on the data set.
  (map #((line %) [1.05 0.0]) line-xs)
  ;; => (2.1 1.05 4.2 3.1500000000000004)
  (map - line-ys [2.1 1.05 4.2 3.1500000000000004])
  ;; => (-0.30000000000000004 0.1499999999999999 0.0 0.14999999999999947)
  )
