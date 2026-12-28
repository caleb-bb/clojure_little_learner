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
;; (Superseded by the ext1 version in Lesson 2 below.)
(comment
  (defn tsqrt [tensor]
    (if (sequential? tensor)
      (mapv tsqrt tensor)
      (Math/sqrt tensor))))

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
  (tsqrt [[49 81 16] [64 25 36]])     ;=> [[7.0 9.0 4.0] [8.0 5.0 6.0]] (ext1 version)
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

;; Lesson 2 (frames 21-32): sum, and line on tensors.
;; Full report: reports/interlude1/lesson-02.md

(comment
  ;; Exercise 1, first version: sum1 with loop/recur.
  (defn sum1 [tensor]
    (loop [remaining tensor
           total 0]
      (if (empty? remaining)
        total
        (recur (rest remaining) (+ total (first remaining))))))

  ;; Exercise 2, by hand (superseded by the ext1 version below).
  (defn sum [tensor]
    (if (sequential? (first tensor))
      (mapv sum tensor)
      (sum1 tensor)))

  ;; Exercise 3: t has shape [2 3 4].
  ;; (sum t)       => rank 2, [2 3]
  ;; (tsqrt t)     => rank 3, [2 3 4]
  ;; (sum (sum t)) => rank 1, [2]
  )

;; Exercise 1, final.
(defn sum1 [tensor] (reduce + tensor))

;; Exercise 4: unary extension with a stopping rank.
(defn ext1 [stopping-rank operation]
  (fn ext1-op [tensor]
    (if (= (rank tensor) stopping-rank)
      (operation tensor)
      (mapv ext1-op tensor))))

;; Math/sqrt as a value needs Clojure 1.12+ (this repo uses 1.12.8).
(def tsqrt (ext1 0 Math/sqrt))
(def sum (ext1 1 sum1))

;; Exercise 5: line built from extended functions.
;; Prediction for the chapter 1 line: ((line [2 7 5 11]) [4 6]) throws an
;; error because it's trying to multiply the whole vector instead of a single
;; scalar and it can't do that.
(defn line [x]
  (fn [θ]
    (let [[w b] θ]
      (t+ (t* w x) b))))

(comment
  (line [2 7 5 11] [4 6])
  ;; ⇒ (fn [θ] (let [[w b] θ] (t+ (t* w [2 7 5 11]) b))) [4 6])
  ;; ⇒ (t+ (t* 4 [2 7 5 11]) 6)
  ;; ⇒ (t+ [8 28 20 44] 6)
  ;; ⇒ [14 34 26 50]
  ;; Grader's note: the call needs another pair of parentheses,
  ;; ((line [2 7 5 11]) [4 6]), and the second line is missing the same
  ;; opening one. Skipped descent lines:
  ;; (t+ [(* 4 2) (* 4 7) (* 4 5) (* 4 11)] 6)
  ;; [(+ 8 6) (+ 28 6) (+ 20 6) (+ 44 6)]

  (sum1 [10.0 12.0 14.0])               ;=> 36.0
  (sum [[1 2] [3 4]])                   ;=> [3 7]
  (sum [[[1 2] [3 4]] [[5 6] [7 8]]])   ;=> [[3 7] [11 15]]
  ((line 7.3) [1.0 0.0])                ;=> 7.3
  ((line [2 7 5 11]) [4 6])             ;=> [14 34 26 50]
  ((line [[2 7] [5 11]]) [4 6])         ;=> [[14 34] [26 50]]
  )
