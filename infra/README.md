# S3 setup for the Library

The Library stores uploaded files in S3, in a separate bucket for each environment. Both
buckets are in `us-east-1` and block all public access.

| Environment | Bucket | `S3_BUCKET` is set in |
| --- | --- | --- |
| Production | `caseymcguiredotcom` | Heroku config |
| Local development | `caseymcguiredotcom-dev` | `.env` |

The files here record settings that live in AWS. Nothing applies them automatically: change the
file first, then apply it by hand.

## `s3-cors-prod.json` and `s3-cors-dev.json`

Each bucket's CORS rules. The browser uploads a file straight to S3 and, to show one, downloads
it straight from S3. S3 refuses both unless the page's origin is listed: the first rule allows
the upload and the second the download. Add an origin to both production rules when the site
gets a new domain, and change the development rules if the local port changes.

Apply a rule (this replaces the bucket's whole rule):

```bash
aws s3api put-bucket-cors --bucket caseymcguiredotcom --cors-configuration file://infra/s3-cors-prod.json
aws s3api put-bucket-cors --bucket caseymcguiredotcom-dev --cors-configuration file://infra/s3-cors-dev.json
```

See what is live:

```bash
aws s3api get-bucket-cors --bucket caseymcguiredotcom
aws s3api get-bucket-cors --bucket caseymcguiredotcom-dev
```

## `s3-app-policy-prod.json` and `s3-app-policy-dev.json`

The permissions of the IAM user whose access key the app uses (`AWS_ACCESS_KEY_ID` and
`AWS_SECRET_ACCESS_KEY`) in each environment. Each environment has its own user, with its
policy attached in the IAM console, so that the key on a development machine cannot reach
production files.

`s3:ListBucket` is needed so that S3 answers "not found" for a missing file. Without it S3
answers "forbidden", and confirming an upload whose file never arrived fails with an error.
