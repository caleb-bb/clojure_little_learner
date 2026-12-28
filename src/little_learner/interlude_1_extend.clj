(ns little-learner.interlude-1-extend
  "Interlude I: The More We Extend, the Less Tensor We Get."
  (:require [little-learner.toys :refer [rank]]))

;; Lesson 1 (frames 1-20): extending functions to tensors.
;; Full report: reports/interlude1/lesson-01.md

(comment
  ;; Exercise 1: same-as charts.
  (+ [6 9 1] [[4 3 8] [7 4 7]])
  [(+ [6 9 1] [4 3 8]) (+ [6 9 1] [7 4 7])]
  [[10 12 9] [13 13 8]]

  (* [[4 6 5] [6 9 7]] 3)
  [(* 3 [4 6 5]) (* 3 [ 6 9 7])]
  [[(* 3 4) (* 3 6) (* 3 5)] [(* 3 6) (* 3 9) (*3 7)]]
  [[12 18 15] [18 27 21]]
  ;; Grader's note: in the second chart the arguments are swapped,
  ;; (* 3 [4 6 5]) for (* [4 6 5] 3). Harmless for *, wrong for -.
  ;; (*3 7) needs a space.
  )

;; Exercise 2: extended unary sqrt.
(defn tsqrt [tensor]
  (if (sequential? tensor)
    (mapv tsqrt tensor)
    (Math/sqrt tensor)))

;; Exercise 3: extended +, written by hand (an earlier step; superseded by ext2).
(comment
  (defn t+ [lhs rhs]
    (let [l-rank (rank lhs) r-rank (rank rhs)]
      (cond
        (= l-rank r-rank 0) (+ lhs rhs)
        (= l-rank r-rank) (mapv t+ lhs rhs)
        (< l-rank r-rank) (mapv (fn [r-deeper] (t+ lhs r-deeper)) rhs)
        (> l-rank r-rank) (mapv (fn [l-deeper] (t+ l-deeper rhs)) lhs))))

  ;; Exercise 4, first pass: extended * by hand.
  (defn t* [lhs rhs]
    (let [l-rank (rank lhs) r-rank (rank rhs)]
      (cond
        (= l-rank r-rank 0) (* lhs rhs)
        (= l-rank r-rank) (mapv t* lhs rhs)
        (< l-rank r-rank) (mapv (fn [r-deeper] (t* lhs r-deeper)) rhs)
        (> l-rank r-rank) (mapv (fn [l-deeper] (t* l-deeper rhs)) lhs)))))

;; Exercise 4: one function that extends any binary scalar operation.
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

(comment
  (tsqrt [[49 81 16] [64 25 36]])     ;=> [[7.0 9.0 4.0] [8.0 5.0 6.0]]
  (t+ 1 1)                            ;=> 2
  (t+ [5 6 7] [2 0 1])                ;=> [7 6 8]
  (t+ 4 [3 6 5])                      ;=> [7 10 9]
  (t+ [3 6 5] 4)                      ;=> [7 10 9]
  (t+ [6 9 1] [[4 3 8] [7 4 7]])      ;=> [[10 12 9] [13 13 8]]
  (t* [[4 6 5] [6 9 7]] 3)            ;=> [[12 18 15] [18 27 21]]
  (t- 10 [1 2])                       ;=> [9 8]
  (t- [1 2] 10)                       ;=> [-9 -8]

  ;; Exercise 5: mismatched shapes are silently truncated by mapv.
  (t+ [1 2 3] [10 20])                ;=> [11 22]
  )
