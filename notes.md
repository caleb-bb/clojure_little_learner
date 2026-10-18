# Notes

These are the notes on The Little Learner. Divided into chapters with Clojure code snippets where appropriate.

## Chapter 0

### Formals, Parameters, Arguments

The meaning of "formal", "parameter", and "argument" can change depending on what context you're in. In the mathematical sense, we can specify a family of functions using parameters, e.g. f(x) = mx + b. m and b are parameters here; when we fix m and b, we pick out a single function that takes an argument; x is the *formal*, the name of an input. In the machine learning context, arguments are data points. This distinction is important because machine learning works by adjusting parameters to move through a space of functions until we find one that gives us the right outputs (for some value of "right") for a given set of inputs. You can think of it as searching the set of functions specified by f(x) = mx + b until we find values of m and b that give us the f we wanted.
