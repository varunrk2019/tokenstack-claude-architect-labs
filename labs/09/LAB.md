# Lab 9: read invoices you can trust

**You need:** Java 21. **Cost:** free offline. With `--live` it reads three invoices on your own API credit.

1. `./start 9`, then `./lab 9`. Everything is accepted. `./check 9`: all six checks fail.
2. `InvoiceCheck.java`: put problems into two piles. Fixable: a wrong sum, a bad date format. Missing: no date, no total.
3. `InvoiceReader.java`: ask again only for fixable problems, with the invoice, the last answer and the exact problem. Three tries at most. Everything else goes to a person.
4. `src/main/resources/invoice.schema.json`: let `invoiceDate` be null.
5. `InvoiceBatch.java`: an answer that didn't end with `end_turn` goes again. Match by ID.
6. `./check 9`. All pass.

`./finish 9` puts the finished code back.
