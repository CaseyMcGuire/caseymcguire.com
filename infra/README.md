# S3 setup for the Library

The Library stores uploaded files in the S3 bucket `caseymcguiredotcom` (region `us-east-1`).
The files here record settings that live in AWS. Nothing applies them automatically: change the
file first, then apply it by hand.

## `s3-cors.json`

The bucket's CORS rule. The browser uploads a file straight to S3, and S3 refuses that unless
the page's origin is listed here. Add an origin when the site gets a new domain or the local
port changes.

Apply it (this replaces the bucket's whole rule):

```bash
aws s3api put-bucket-cors --bucket caseymcguiredotcom --cors-configuration file://infra/s3-cors.json
```

See what is live:

```bash
aws s3api get-bucket-cors --bucket caseymcguiredotcom
```

## `s3-app-policy.json`

The permissions of the IAM user whose access key the app uses (`AWS_ACCESS_KEY_ID` and
`AWS_SECRET_ACCESS_KEY`). It is attached to that user in the IAM console.

`s3:ListBucket` is needed so that S3 answers "not found" for a missing file. Without it S3
answers "forbidden", and confirming an upload whose file never arrived fails with an error.
