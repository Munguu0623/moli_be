1) Бүртгэл (Register / Sign-up)
Request талбарууд

full_name – заавал

email  phone – хоёуланг дэмжиж болно

password – (имэйл бүртгэлтэй үед) 8+ тэмдэгт, uppercase/lowercase/number/ спец

otp_code – (утсаар бүртгэх үед) 6 оронтой OTP

role – "student" (default), "expert" гэх мэт (RBAC)

accept_tos – true (TOS зөвшөөрсөн эсэх, хувилбарын хамт)

referral_code – сонголт

locale – "mn"/"en" (сонголт)

device – { platform, app_version, push_token } (сонголт – push/analytics-д хэрэгтэй)

Сервер талын шалгалт

Email unique / Phone unique

Password strength (имэйл урсгалд)

OTP таарч байгаа эсэх, хүчинтэй хугацаа (утас урсгалд)

TOS accepted + version

Response

user – { id, full_name, email/phone, role }

access_token (JWT, 15–30 мин)

refresh_token (JWT, 7–30 хоног, rotate)

requires_profile_setup (bool) – профайл дутуу бол UI-д чиглүүлнэ

Firebase Auth ашиглавал: client-д Firebase-аар sign-in хийгээд idToken-оо серверт /auth/exchange рүү өгнө → сервер access+refresh JWT буцаана. (Дээрх талбаруудын зарим нь profile complete үе шатанд очно.)

2) Нэвтрэх (Login / Sign-in)
Имэйл + нууц үгээр

email, password

device – { platform, app_version, push_token } (сонголт)

Утас + OTP (passwordless)

phone, otp_code

(эсвэл Firebase Phone Auth-ын idToken → /auth/exchange)

Response (аль алинд нь ижил)

user, access_token, refresh_token

Firebase-ийн idToken → /auth/exchange → JWT гаргах урсгалыг системийн зураглалд тод харуулсан (Flutter App → Firebase → Spring Boot JWT).

3) Нууц үг сэргээх (Forgot/Reset Password)
3.1 Forgot (эхлүүлэх)

Input: email эсвэл phone

Сонголт: channel = "email"/"sms"

Сервер: reset token ( эсвэл 6 оронтой otp_code ) үүсгээд имэйл/SMS илгээнэ.

Response: ok: true

3.2 Verify + Reset (дуусгах)

Имэйл линк урсгал: reset_token, new_password

OTP урсгал: phone, otp_code, new_password

Response: ok: true (+ шууд login хийлгэх бол JWT буцааж болно)

4) Давхар хамгаалалт / сешн

Refresh token rotation (+ blacklist/jti)

Device table (сонголт): user-ийн push_token ба идэвхтэй төхөөрөмжүүдийг удирдана.

2FA/OTP (админд заавал, энгийн хэрэглэгчид сонголт) – админ хэсгийн 2FA санаачлага.

5) Минимал DB загвар (шийдэлд бэлэн)

users

id (uuid)

full_name

email (uniq, nullable)

phone (uniq, nullable)

password_digest (nullable – phone/OTP only бол хоосон байж болно)

role (student|expert|admin)

locale, avatar_url

tos_version, tos_accepted_at

created_at, updated_at

auth_identities (optional, олон провайдер холбох бол)

id, user_id (fk)

provider (email|phone|google|apple|firebase_phone)

provider_uid / email_verified / phone_verified

created_at

otp_codes

id, user_id (nullable), destination (email/phone)

code (6 оронтой), purpose (signup|login|reset)

expires_at, consumed_at, attempts

password_resets

id, user_id

reset_token (jti/uuid), expires_at, used_at

refresh_tokens

id, user_id, jti, revoked_at, expires_at, user_agent, ip

6) API Surface (жишээ)
POST /auth/register
POST /auth/login
POST /auth/exchange            # Firebase idToken → access+refresh JWT
POST /auth/refresh             # rotate refresh
POST /auth/logout              # revoke refresh by jti
POST /auth/forgot              # {email|phone}
POST /auth/reset               # {reset_token,new_password} | {phone,otp_code,new_password}
GET  /me                       # profile
PATCH /me                      # name, locale, avatar (pre-signed URL)

7) Валидацийн дүрэм (шалгалт товчилсон)

Email формат, phone E.164, password strength

OTP: 6 оронтой, 3–5 оролдлогын лимит, 5–10 мин TTL

Refresh rotation: хуучныг revoked_at тэмдэглээд шинээр үүсгэнэ

TOS: accept_tos=true + tos_version хадгал