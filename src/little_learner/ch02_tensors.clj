(ns little-learner.ch02-tensors
  "Chapter 2: The More We Learn, the Tenser We Become.")

;; Lesson 1 (frames 1-25): scalars, tensors, and rank.
;; Full report: reports/ch02/lesson-01.md

;; Exercise 1
(defn scalar? [x] (number? x))
;; Grader's note: (def scalar? number?) is an equivalent shorter form.

;; Exercise 2
(defn rank [tensor]
  (loop [remaining tensor
         rank 0]
    (if  (sequential? remaining)
      (recur (first remaining) (inc rank))
      rank)))

(comment
  ;; Exercise 3
  ;; Predictions:
  ;; 9 => 0
  ;; [8] => 1
  ;; [[[[8]]]] => 4
  ;; [[[5] [6] [7]] [[8] [9] [0]]] => 3
  ;; [[[8 9] [4 7]]] => 3
  (map rank [9, [8], [[[[8]]]], [[[5] [6] [7]] [[8] [9] [0]]], [[[8 9] [4 7]]]])
  ;; => (0 1 4 3 3)

  ;; Exercise 4: rank returns 2 because it goes depth-first and follows the
  ;; head all the way to the bottom of the very first list. It's equivalent to
  ;; counting left brackets and then stopping without verifying that the
  ;; tensor is not ragged.
  (rank [[1 2] [3]])
  ;; => 2
  )
