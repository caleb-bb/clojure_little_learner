# Chapter 3, Lesson 2

Consider the `revise-once` function:


```clojure
(defn revise-once [obj]
  (fn [α]
    (fn [θ]
      (let [[w b] θ]
        [(- w (* α (rate-of-change obj θ))) b]))))
```


To start with, we use our objective function (which is a loss function) and feed that, along with θ, to `rate-of-change`. That tells us how fast the instantaneous rate of change and which way the slope points. We multiply that by the learning rate to get a "nudge" amount, which is how much we change the weight by. This all makes up the revision function. We continuously feed the output of the revision function back into the revision function to converge to the right value.

The Law of Revision is, `new θ_0 = θ_0 - (α x rate of change of loss with respect to θ_0)`. The function I described in the previous paragraph is an instantiation of this Law.

## Exercises

### Exercise 1


```clojure
(obj [0.0 0.0])
;; => 33.21
user> (obj [0.0099 0.0])
;; => 32.5892403
user> (/ (- 32.5892403 33.21) 0.0099)
;; => -62.70300000000007
```


The minus sign in -62.70 tells us that the rate of change is negative, so the loss is going down as the weight goes up. so the weight should go higher.

### Exercise 2


```clojure
(defn rate-of-change [obj θ] 
  (let [[w b] θ]
    (/ (- (obj [(+ w 0.0099) b]) (obj θ)) 0.0099)))
```


### Exercise 3


```clojure
(defn revise-once [obj]
  (fn [α]
    (fn [θ]
      (let [[w b] θ]
        [(- w (* α (rate-of-change obj θ))) b]))))
```


The law subtracts because the slope of the loss says which way is *uphill*, so we want to go the opposite way.

| Weight | Slope | `w - (0.01 * slope)` | Up or down? |
|---|---|---|---|
| 0.0| -62.70| 0.627 | up |
| 2.0|57.30| 1.427 |down |

### Exercise 4


```clojure
(defn train-n-times [n obj α θ]
  (take (inc n ) (iterate ((revise-once obj) α) θ)))
```


```clojure
user> (map (fn [θ] [θ (obj θ)]) (train-n-times 10 obj 0.01 [0.0 0.0]))
;; => ([[0.0 0.0] 33.21]
 [[0.6270300000000006 0.0] 5.502108626999984]
 [[0.8778420000000005 0.0] 1.024151308919995]
 [[0.9781668000000003 0.0] 0.2898002586671985]
 [[1.0182967200000002 0.0] 0.16515293888275173]
 [[1.0343486880000001 0.0] 0.14234890701964012]
 [[1.0407694752 0.0] 0.13755607764250238]
 [[1.04333779008 0.0] 0.13633155123054422]
 [[1.044365116032 0.0] 0.1359525575199846]
 [[1.0447760464128 0.0] 0.13581869073243652]
;; =>  [[1.04494041856512 0.0] 0.13576798092888528])
```


> how do the steps change in size, and why, when α is always 0.01?

Because `revise-once` multiplies the learning rate α by the output of `rate-of-change`.

1. The steps get smaller as the weight nears 1.05.
2. Near the bottom, the slope is smaller, so the rate of change (absolute value) gets lower. Technically it's getting higher since it's negative but, you know what I mean.

### Exercise 5

I'm guessing that the first one will not get as close to 1.05, while the second one will get close to 1.05 much faster.


```clojure
user> (map (fn [θ] [θ (obj θ)]) (train-n-times 10 obj 0.001 [0.0 0.0]))
(map (fn [θ] [θ (obj θ)]) (train-n-times 10 obj 0.05 [0.0 0.0])
     )
;; => ([[0.0 0.0] 33.21]
 [[0.06270300000000006 0.0] 29.377660986269994]
 [[0.12164382000000007 0.0] 25.99035590832577]
 [[0.17704819080000056 0.0] 22.99634583556657]
 [[0.22912829935200052 0.0] 20.349910467742166]
 [[0.2780836013908805 0.0] 18.010647793250193]
 [[0.3241015853074279 0.0] 15.942855253595683]
 [[0.36735849018898253 0.0] 14.114982927511964]
 [[0.4080199807776436 0.0] 12.499150352422111]
 [[0.44624178193098507 0.0] 11.070719576576165]
;; =>  [[0.482170275015126 0.0] 9.80791789729193]);; => ([[0.0 0.0] 33.21]
 [[3.1351500000000034 0.0] 130.57051567500042]
 [[-3.1351500000000754 0.0] 525.599415675019]
 [[9.405450000000656 0.0] 2094.541341075328]
 [[-15.675750000004253 0.0] 8392.656391879267]
 [[34.48665000001475 0.0] 33540.421896704596]
 [[-65.83815000002326 0.0] 134220.87331276835]
 [[134.81145000005276 0.0] 536763.9001834984]
 [[-266.48774999951127 0.0] 2147293.5652440297]
 [[536.1106499996168 0.0] 8588697.110340375]
;; =>  [[-1069.0861499986395 0.0] 3.435574152101732E7])
```


(For α = 0.03) I think it will switch sides because it's halfway between 0.01 and 0.05

I was wrong. It gets closer. 0.04 switches, tho

0.05 always explodes because, even though it changes direction, it gets further away from the bottom, which makes the slope steeper, which causes a bigger jump in the opposite direction, which gets further away from the bottom...

## Teach-back

1. The rate of change tells you the "slope underfoot", i.e. how close to the minimum
2. We need a learning rate to control how fast we advance. If it's too small, we don't get there fast enough, or at all, within the number of iterations we have. If it's too big, we can overshoot and explode and *also* never reach the minimum.
3. Because the slope changes each time. We're dealing with curved surfaces here that have different instantaneous rates-of-change at any point.

---

## Grader's notes

Result: **passed**. "(For α = 0.03)" in exercise 5 was added for context, and the exercise 3 table had its separator row added so it renders. The rest of the wording above is Caleb's.

Checks, run against the live definitions (all pass; the exercise 4 and 5 logs reproduce exactly):

```clojure
(rate-of-change obj [0.0 0.0])          ;=> -62.70300000000007
(rate-of-change obj [2.0 0.0])          ;=> 57.296999999999805
(((revise-once obj) 0.01) [0.0 0.0])    ;=> [0.6270300000000006 0.0]
```

- **Intro:** α × rate of change is the *step*. The *nudge* is the 0.0099 used to measure the slope. Also, the rate is measured across that small nudge, so it approximates the instantaneous rate.
- **Exercise 4:** the weights settle near 1.045 instead of 1.05 because the slope is measured between `w` and `w + 0.0099`. That matches the slope at the midpoint, about 0.005 to the right of `w`.
- **Exercise 5, α = 0.03:** the prediction was right. The weight does switch sides of the *bottom* (about 1.045) on every step, and it also gets closer each time. At 0.04 it switches sides too, but gets farther away. For this loss, each revision multiplies the distance from the bottom by 1 − 60α, so it settles when α is below about 0.033 and explodes above that.
- **Teach-back 1** covers the size of the rate. Its sign says which way is uphill, as exercise 3 and the intro explain.
