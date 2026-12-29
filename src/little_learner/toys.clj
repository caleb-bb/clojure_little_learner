(ns little-learner.toys
  "Final definitions (the book's red boxes and toy chests).

  Chapter files are scratch space for exercises. Once a definition is
  final, it moves here, so later chapters can require it from one place:

    (:require [little-learner.toys :refer [line]])")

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

;; Interlude I, lesson 2: unary extension with a stopping rank.
(defn ext1 [stopping-rank operation]
  (fn ext1-op [tensor]
    (if (= (rank tensor) stopping-rank)
      (operation tensor)
      (mapv ext1-op tensor))))

(defn sum1 [tensor] (reduce + tensor))

(def tsqrt (ext1 0 Math/sqrt))
(def sum (ext1 1 sum1))

;; Chapter 1's line, rebuilt from extended functions (Interlude I), so x
;; may be a tensor.
(defn line [x]
  (fn [θ]
    (let [[w b] θ]
      (t+ (t* w x) b))))

;; Chapter 3: loss.
(def tsqr (ext1 0 (fn [x] (* x x))))

(defn l2-loss [model]
  (fn [xs ys]
    (fn [θ]
      (->> ((model xs) θ)
           (t- ys)
           (tsqr)
           (sum)))))

;; Chapter 3, lesson 2: revising the weight (θ₀) only.
(defn rate-of-change [obj θ]
  (let [[w b] θ]
    (/ (- (obj [(+ w 0.0099) b]) (obj θ)) 0.0099)))

(defn revise-once [obj]
  (fn [α]
    (fn [θ]
      (let [[w b] θ]
        [(- w (* α (rate-of-change obj θ))) b]))))

(defn train-n-times [n obj α θ]
  (take (inc n) (iterate ((revise-once obj) α) θ)))
