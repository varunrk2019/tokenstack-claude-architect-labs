# What to report in a review

Report only these:
- **Wrong result.** The code does something different from its comment, its name or its caller's expectation.
- **Money.** Wrong amount, wrong unit (rupees or paise), rounding, or a payment that can run twice.
- **Data leaves.** A secret, or a customer's personal details, in a log, a URL or a tool's answer.

Severity, with examples:
- `blocker`: a customer gets the wrong amount. `refund(paise)` passed to a method that wants rupees.
- `major`: wrong in a case that will happen. `hours > 48` where the rule says "48 or more".
- `minor`: wrong only in a case that is very unlikely. Say why it's unlikely.

Skip:
- Names, formatting, missing comments, "consider using ...".
- Anything the compiler or our tests already catch.
- Code that this change didn't touch.

For each finding give the file, the line, what goes wrong with an example value, and the fix.
If you find nothing, return an empty list. Don't fill it.
