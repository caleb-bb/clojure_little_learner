(ns little-learner.toys
  "Final definitions (the book's red boxes and toy chests).

  Chapter files are scratch space for exercises. Once a definition is
  final, it moves here, so later chapters can require it from one place:

    (:require [little-learner.toys :refer [line]])")

;; Chapter 1, frame 25.
(defn line [x]
  (fn [θ]
    (let [[w b] θ]
      (+ (* w x) b))))

;; Chapter 2, frames 9 and 25.
(defn scalar? [x] (number? x))

(defn rank [tensor]
  (loop [remaining tensor
         rank 0]
    (if (sequential? remaining)
      (recur (first remaining) (inc rank))
      rank)))

;; Chapter 2, frame 44 (accumulator-passing shape) and frame 42's footnote.
(defn shape [tensor]
  (loop [final-shape []
         remaining tensor]
    (if (sequential? remaining)
      (recur (conj final-shape (count remaining)) (first remaining))
      final-shape)))

(defn scalars [tensor] (apply * (shape tensor)))

;; Interlude I: extended functions.
(defn tsqrt [tensor]
  (if (sequential? tensor)
    (mapv tsqrt tensor)
    (Math/sqrt tensor)))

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
