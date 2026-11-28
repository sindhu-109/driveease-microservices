# ADMIN signup

Public signup supports `USER` and `ADMIN` accounts. An `ADMIN` creates `DRIVER`
accounts from **Manage Drivers**; drivers do not self-register or select a
privileged role from the public signup page. The User Service hashes passwords
with its existing BCrypt encoder, and signin returns the stored role in the JWT.

To create an administrator, open **Create Account**, choose **Admin**, enter a
username and password, and submit. Sign in with that account; the frontend
redirects ADMIN users to `/admin`. Admin API permissions are still enforced by
the backend services. Drivers use the same login page and are redirected to
`/driver`.
