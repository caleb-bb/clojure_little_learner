# Notes

These are the notes on The Little Learner. Divided into chapters with Clojure code snippets where appropriate.

## Chapter 0

### Formals, Parameters, Arguments

The meaning of "formal", "parameter", and "argument" can change depending on what context you're in. In the mathematical sense, we can specify a family of functions using parameters, e.g. f(x) = mx + b. m and b are parameters here; when we fix m and b, we pick out a single function that takes an argument; x is the *formal*, the name of an input. In the machine learning context, arguments are data points. This distinction is important because machine learning works by adjusting parameters to move through a space of functions until we find one that gives us the right outputs (for some value of "right") for a given set of inputs. You can think of it as searching the set of functions specified by f(x) = mx + b until we find values of m and b that give us the f we wanted.

## Chapter 1

### Lesson 1 teach-back: parameterized functions

Normally, in programming, we know what the inputs are and we use the rule to compute the output. This part of programming is reversed. In machine learning, we know the inputs and the outputs, and it's the rules that we need to compute. Specifically, we need to find numbers that make the rules map the inputs to the given outputs. The unknown parts of the rules are the parameters, so finding values for the parameters that make the mapping work is what we do. The data we're given that have to map to the right outputs are called arguments.

This changes how we write the function. We begin by writing a higher-order function that takes the data (arguments) first and returns another function. The function it returns already has the data baked in, but still needs its parameters. This is partial application, split by role: data on the outside, parameters on the inside. (It isn't strict currying, which takes one argument at a time; the inner function takes w and b together.) For example, if we take `y = wx + b` and parameterize it, we wind up with a function where x is already known. That function doesn't compute w and b itself: given a candidate w and b, it returns a y. We use it inside a search, trying values of w and b until the ys it produces match the data.

x comes first because it's what we already know, from the data. w and b come last because they're unknown and get filled in repeatedly during the search. The argument order follows the order in which we know things.
