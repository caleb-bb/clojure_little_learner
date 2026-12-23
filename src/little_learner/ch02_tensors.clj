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

;; Lesson 2 (frames 26-51): shape, and accumulator passing.
;; Full report: reports/ch02/lesson-02.md

;; Exercise 1: wrapped recursive `shape`.
(comment
  (defn shape [tensor]
    (if (number? tensor) [] (into [(count tensor)] (shape (first tensor)))))

  ;; Exercise 2: same-as chart.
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
  ;; For the assigned one, `shape` gives `[2 3 1]`.
  (shape [[[5] [6] [8]] [[7] [9] [5]]])
  ;; Grader's note: the chart uses [[1 2 3] [4 5 6]] rather than the assigned
  ;; tensor; accepted, and the assigned one was answered correctly.
  )

;; Exercise 3: accumulator-passing `shape` (the live definition).
(defn shape [tensor]
  (loop [final-shape []
         remaining tensor]
    (if (sequential? remaining)
      (recur (conj final-shape (count remaining)) (first remaining))
      final-shape)))

(comment
  ;; Exercise 4 (run with the loop version of shape only)
  (def tensors
    [9
     [8]
     [[[[8]]]]
     [[[5] [6] [7]] [[8] [9] [0]]]
     [[[8 9] [4 7]]]])
  (map shape tensors)
  ;; => ([] [1] [1 1 1 1] [2 3 1] [1 2 2])

  ;; Law of Rank and Shape
  (defn same? [t] (= (count (shape t)) (rank t)))
  (map same? tensors)
  ;; => (true true true true true)
  )

;; Exercise 5: total number of scalars in a tensor.
(defn scalars [tensor] (apply * (shape tensor)))

(comment
  (scalars 9)
  ;; => 1, which is correct because 9 is one scalar.
  )
