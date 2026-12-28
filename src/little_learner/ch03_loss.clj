(ns little-learner.ch03-loss
  "Chapter 3: Running Down a Slippery Slope."
  (:require [little-learner.toys :refer [ext1 line sum t-]]))

;; Lesson 1 (frames 1-29): loss and l2-loss.
;; Full report: reports/ch03/lesson-01.md

(def line-xs [2.0 1.0 4.0 3.0])
(def line-ys [1.8 1.2 4.2 3.3])

(comment
  ;; Exercise 1: l2-loss by hand for θ = [0.0 0.0].
  ;; predicted ys: [0.0 0.0 0.0 0.0]
  ;; differences: [1.8 1.2 4.2 3.3]
  ;; squares: [3.25 1.44 17.64 10.89]
  ;; 33.22 = l2-loss
  ;; Grader's note: 1.8² is 3.24, not 3.25, so the loss is 33.21.

  ;; Exercise 2: why not just sum the differences?
  (sum [4.0 -3.0 0.0 -4.0 3.0])
  ;; ⇒ 0.0
  ;; Reports zero loss: the errors cancel.
  )

;; Exercise 2: extended square.
(def tsqr (ext1 0 (fn [x] (* x x))))
;; Grader's note: as first written this was missing one closing parenthesis.

;; Exercise 3: l2-loss for a line (an earlier step; superseded by exercise 4).
(comment
  (defn l2-loss [xs ys]
    (fn [θ]
      (->> ((line xs) θ)
           (t- ys)
           tsqr
           sum))))

;; Exercise 4: l2-loss for any model.
(defn l2-loss [model] ;; Once, when we choose the formula. This is the loss function.
  (fn [xs ys] ;; Once per data set. This "expectant function" wants a data set.
    (fn [θ] ;; A gajillion times during training as we home in on params. This "objective function" wants params.
      (->> ((model xs) θ)
           (t- ys)
           (tsqr)
           (sum)))))

(comment
  ;; Exercise 5: hunting for a good θ by hand.
  (def obj ((l2-loss line) line-xs line-ys))
  (obj [10.0 0.0])     ;; => 2403.2099999999996
  (obj [5.0 0.0])      ;; => 468.21
  (obj [3.0 0.0])      ;; => 114.21000000000001
  (obj [2.0 0.0])      ;; => 27.21
  (obj [1.5 0.0])      ;; => 6.21
  (obj [1.25 0.0])     ;; => 1.3349999999999997
  (obj [1.125 0.0])    ;; => 0.3037499999999999
  (obj [1.05125 0.0])  ;; => 0.13504687499999993

  ;; Checks
  (sum (tsqr [4.0 -3.0 0.0 -4.0 3.0]))   ;; => 50.0
  (obj [0.0 0.0])                        ;; => ~33.21
  (obj [1.0 0.0])                        ;; => ~0.21
  )
