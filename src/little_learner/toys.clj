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
