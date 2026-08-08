# ToDo Kanban frontend yaratish uchun GPT prompt

Quyidagi topshiriq asosida mavjud Spring Boot backend uchun to'liq ishlaydigan web frontend yarating. Faqat statik maket emas, backend API bilan integratsiya qilingan, responsive va production darajasiga yaqin ilova bo'lsin.

## Loyiha maqsadi

Ro'yxatdan o'tish va JWT orqali tizimga kirish imkoniyati mavjud zamonaviy ToDo Kanban board yarating. Foydalanuvchi task yaratishi, tahrirlashi, o'chirishi va kartalarni ustunlar orasida drag-and-drop qilishi kerak. Karta boshqa ustunga tashlanganda backenddagi task statusi ham darhol yangilanishi shart.

## Texnologiyalar

- NextJs + TypeScript
- Tailwind CSS
- Drag-and-drop uchun `@dnd-kit/core` va `@dnd-kit/sortable`
- API so'rovlari uchun @tanstack/react-query
- Iconlar uchun Lucide React
- Server state uchun TanStack Query ishlatish tavsiya qilinadi
- Server-side backend URL: `BACKEND_API_URL`, local qiymati `http://localhost:8080`
- Browserdan Spring Bootga to'g'ridan-to'g'ri cross-origin request yubormang; Next.js rewrite/proxy orqali bir xil origin ishlating

## Vizual yo'nalish

Oddiy admin panel shabloniga o'xshamaydigan, toza va o'ziga xos productivity workspace yarating.

- Uslub: iliq oq/qog'oz rangli fon, to'q ko'k-qora matn, statuslarga mos coral, amber, ko'k va yashil aksentlar
- Sarlavhalar uchun `DM Serif Display`, interfeys matni uchun `Manrope` shriftidan foydalaning
- Fon mutlaqo tekis bo'lmasin: juda yengil grid/noise pattern va xira rangli geometrik shakllar ishlating
- Kartalarda nozik soya, aniq border, yaxshi whitespace va status rangli yuqori chiziq bo'lsin
- Animatsiyalar mazmunli bo'lsin: sahifa ochilishida staggered reveal, drag paytida karta ko'tarilishi, drop zone yoritilishi
- Desktopda board gorizontal 4 ustun, mobil ekranda gorizontal scroll yoki qulay stacked layout bo'lsin
- Klaviatura orqali boshqarish, ko'rinadigan focus state va yetarli rang kontrastini ta'minlang

## Sahifalar

### 1. Login

- Username va password maydonlari
- Login tugmasi, loading va server xatosi holatlari
- `Hisobingiz yo'qmi? Ro'yxatdan o'ting` havolasi Register sahifasiga olib o'tsin
- Muvaffaqiyatli login javobidagi `accessToken`, `refreshToken`, `expiresIn` va `refreshExpiresIn` qiymatlarini auth oqimida boshqaring
- Keyingi himoyalangan so'rovlarda `Authorization: Bearer <accessToken>` headerini yuboring
- Access token muddati tugaganda refresh token orqali yangi token juftligini avtomatik oling
- Faqat refresh token ham yaroqsiz yoki muddati o'tgan bo'lsa sessiyani tozalab Login sahifasiga qaytaring

### 2. Register

- Username, password va confirm password maydonlari
- Passwordni ko'rsatish/yashirish tugmasi
- Username bo'sh bo'lmasligi, password yetarli uzunlikda bo'lishi va ikkala password bir xil bo'lishini client-side tekshiring
- Confirm password faqat frontend validatsiyasi uchun ishlatilsin, backendga yuborilmasin
- `role` maydonini ko'rsatmang va backendga yubormang; server yangi foydalanuvchini avtomatik `USER` qiladi
- Register tugmasida loading holati bo'lsin va takroriy submitning oldini oling
- `409 Conflict` qaytsa backenddagi `message`ni username maydoni ostida ko'rsating
- Muvaffaqiyatli ro'yxatdan o'tganda success toast ko'rsatib Login sahifasiga yo'naltiring; avtomatik login qilmang, chunki register response token qaytarmaydi
- `Hisobingiz bormi? Kirish` havolasi Login sahifasiga olib o'tsin
- Login va Register sahifalari bir xil vizual uslubda, mobil qurilmalarda ham qulay bo'lsin

### 3. Kanban board

Header tarkibi:

- Ilova logotipi va `My Tasks` sarlavhasi
- Qidiruv maydoni
- `New task` tugmasi
- Foydalanuvchi username/avatar menyusi va logout

Board ustunlari:

| UI nomi | Backend statusi | Rang |
|---|---|---|
| Created | `CREATED` | coral |
| In progress | `IN_PROGRESS` | blue |
| Completed | `COMPLETED` | green |
| Cancelled | `CANCELLED` | muted gray/red |

Har bir ustun headerida tasklar soni ko'rsatilsin. `DELETED` alohida ustun bo'lmasin, chunki delete endpoint taskni bazadan o'chiradi.

Task kartasida quyidagilar bo'lsin:

- Title
- Message qisqa preview
- Status badge
- Edit va delete actionlari
- Drag handle

Bo'sh ustunlarda tushunarli empty state va karta tashlash mumkinligini ko'rsatuvchi drop zone bo'lsin.

### 4. Task yaratish/tahrirlash

Modal yoki side panel ishlating:

- `title` input
- `message` textarea
- Yaratishda status default `CREATED`
- Tahrirlashda status select
- Save, cancel, loading va validation holatlari
- Muvaffaqiyatli saqlanganda modal yopilib board yangilansin

## Backend API kontrakti

Base path: `/api/v1`

### Register

Endpoint ochiq, JWT token talab qilinmaydi.

```http
POST /api/v1/auth/register
Content-Type: application/json

{
  "username": "new-user",
  "password": "secure-password"
}
```

Muvaffaqiyatli response:

```json
{
  "id": 2,
  "username": "new-user",
  "role": "USER"
}
```

Username oldin ro'yxatdan o'tgan bo'lsa:

```http
HTTP/1.1 409 Conflict
```

```json
{
  "message": "`username` already exists"
}
```

Register requestida `confirmPassword`, `role`, `id` yoki tasklar yuborilmasin. Response tarkibida JWT yo'q, shuning uchun muvaffaqiyatli registerdan keyin foydalanuvchi Login sahifasiga o'tishi kerak.

### Login

```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "username": "user",
  "password": "password"
}
```

Javob:

```json
{
  "id": 1,
  "username": "user",
  "role": "USER",
  "accessToken": "access-jwt-token",
  "refreshToken": "refresh-jwt-token",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "refreshExpiresIn": 2592000
}
```

`expiresIn` access tokenning soniyalardagi muddati, `refreshExpiresIn` refresh tokenning soniyalardagi muddati.

### Tokenni yangilash

Endpoint ochiq, `Authorization` header talab qilmaydi. Refresh token request body ichida yuboriladi.

```http
POST /api/v1/auth/refresh
Content-Type: application/json

{
  "refreshToken": "refresh-jwt-token"
}
```

Muvaffaqiyatli response Login response bilan bir xil formatda yangi access va refresh token juftligini qaytaradi:

```json
{
  "id": 1,
  "username": "user",
  "role": "USER",
  "accessToken": "new-access-jwt-token",
  "refreshToken": "new-refresh-jwt-token",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "refreshExpiresIn": 2592000
}
```

Refresh requestida access token yuborilmasin. Backend faqat `tokenType: refresh` claimiga ega, imzosi va muddati to'g'ri refresh tokenni qabul qiladi. Yaroqsiz, access turidagi yoki muddati o'tgan token uchun `401 Unauthorized` qaytadi.

### Tasklarni olish

```http
GET /api/v1/task
Authorization: Bearer <token>
```

Task response shakli:

```json
{
  "id": 12,
  "status": "CREATED",
  "title": "Landing page",
  "message": "Hero sectionni yakunlash"
}
```

### Task yaratish

```http
POST /api/v1/task
Authorization: Bearer <token>
Content-Type: application/json

{
  "title": "Yangi task",
  "message": "Task tavsifi",
  "status": "CREATED"
}
```

Oddiy foydalanuvchi uchun `userId` yubormang. Backend task egasini JWT orqali aniqlaydi.

### Task tahrirlash

```http
PUT /api/v1/task/{id}
Authorization: Bearer <token>
Content-Type: application/json

{
  "title": "Yangilangan title",
  "message": "Yangilangan tavsif",
  "status": "IN_PROGRESS"
}
```

Backend partial update qabul qiladi: faqat o'zgargan fieldni yuborish mumkin.

### Task o'chirish

```http
DELETE /api/v1/task/{id}
Authorization: Bearer <token>
```

Delete bosilganda tasdiqlash dialogi ko'rsatilsin. Muvaffaqiyatli javobdan so'ng task boarddan olib tashlansin.

## Frontend auth va refresh token arxitekturasi

Next.js App Router Route Handlerlarini BFF (Backend for Frontend) sifatida ishlating. Refresh tokenni `localStorage` yoki client-side JavaScript o'qiy oladigan cookie ichida saqlamang.

`.env.local` misoli:

```dotenv
BACKEND_API_URL=http://localhost:8080
```

`BACKEND_API_URL` server-side env bo'lsin, `NEXT_PUBLIC_` prefiksi ishlatilmasin. Task requestlari uchun Next.js rewrite/proxy yarating: browser `/backend/api/v1/task`ga murojaat qiladi, Next.js uni `${BACKEND_API_URL}/api/v1/task`ga uzatadi. `Authorization` header proxy orqali saqlanib o'tishi kerak. Shu yo'l bilan Spring Bootda alohida CORS sozlamasiga ehtiyoj qolmaydi.

### Tokenlarni saqlash

- Access tokenni client auth store/context ichida memoryda saqlang; himoyalangan Spring Boot API so'rovlariga Bearer token sifatida qo'shing
- Refresh tokenni Next.js server Route Handler orqali `HttpOnly`, `Secure` (productionda), `SameSite=Lax`, `Path=/` cookie ichida saqlang
- Cookie `Max-Age` qiymatini backenddagi `refreshExpiresIn` bo'yicha belgilang
- Refresh tokenni React component, browser console, URL, analytics yoki loglarda ko'rsatmang
- `localStorage` va `sessionStorage`ga refresh token yozmang

### Next.js auth Route Handlerlari

Quyidagi ichki endpointlarni yarating:

1. `POST /api/auth/login`: credentialsni Spring Boot `POST /api/v1/auth/login`ga yuboradi, response ichidagi refresh tokenni HttpOnly cookiega yozadi va browserga refresh tokensiz user ma'lumoti, access token hamda `expiresIn`ni qaytaradi.
2. `POST /api/auth/refresh`: HttpOnly cookiedagi refresh tokenni server tomonda o'qiydi, Spring Boot `POST /api/v1/auth/refresh`ga `{ "refreshToken": "..." }` yuboradi, qaytgan yangi refresh token bilan cookieni almashtiradi va clientga yangi access token, user ma'lumoti hamda `expiresIn`ni qaytaradi.
3. `POST /api/auth/logout`: refresh cookie'ni `Max-Age=0` bilan o'chiradi. Backendda revoke/logout endpoint yo'qligi sababli bu faqat client sessiyasini tugatadi.

Route Handler backend xatolarini mos HTTP status bilan clientga qaytarsin, lekin token yoki maxfiy backend tafsilotlarini response/logga chiqarmasin. Developmentda `Secure=false`, productionda `Secure=true` bo'lsin.

### Avtomatik refresh oqimi

1. Login muvaffaqiyatli bo'lganda access token va uning expiration vaqtini auth storega yozing.
2. Sahifa reload bo'lganda memorydagi access token yo'qoladi; protected UI ochilishidan oldin bir marta `POST /api/auth/refresh` chaqirib sessiyani tiklang. Shu paytda full-page auth loading/skeleton ko'rsating va Login sahifasiga erta redirect qilmang.
3. Access token tugashidan taxminan 60 soniya oldin background refresh qilish mumkin, ammo browser timerlari ishonchsiz bo'lgani uchun `401` fallback majburiy bo'lsin.
4. Protected API `401` qaytarsa markaziy API client bir marta `/api/auth/refresh`ni chaqirsin, yangi access tokenni saqlasin va original requestni aynan bir marta qayta yuborsin.
5. Bir vaqtda bir nechta request `401` qaytarsa faqat bitta refresh request ishlasin (`single-flight` promise/mutex). Qolgan requestlar shu natijani kutsin.
6. Login, register va refresh requestlariga interceptor avtomatik refresh qo'llamasin; aks holda cheksiz loop yuz berishi mumkin.
7. Refresh ham `401` qaytarsa auth state, TanStack Query cache va refresh cookie'ni tozalab Login sahifasiga o'ting. Foydalanuvchiga `Sessiya muddati tugadi` xabarini ko'rsating.
8. Har bir requestni faqat bir marta retry qiling, masalan request configda `_retry` flag saqlang. Cheksiz refresh/retry loopga yo'l qo'ymang.
9. Logoutda `/api/auth/logout`ni chaqiring, auth state va barcha userga tegishli query cache'ni tozalang, keyin Login sahifasiga o'ting.

### TypeScript turlari

```ts
type BackendAuthResponse = {
  id: number;
  username: string;
  role: 'USER' | 'ADMIN';
  accessToken: string;
  refreshToken: string;
  tokenType: 'Bearer';
  expiresIn: number;
  refreshExpiresIn: number;
};

type ClientAuthResponse = Omit<
  BackendAuthResponse,
  'refreshToken' | 'refreshExpiresIn'
>;

type RefreshTokenRequest = {
  refreshToken: string;
};
```

`BackendAuthResponse` faqat Next.js server Route Handler ichida ishlatilsin. Client componentlarga refresh token uzatilmasin.

## Drag-and-drop va status yangilanishi

Bu eng muhim funksional talab:

1. Yangi yaratilgan task avtomatik ravishda `Created` ustunida ko'rinsin.
2. Masalan, `Created` kartasi `In progress` ustuniga tashlanganda UI holatini darhol `IN_PROGRESS`ga o'zgartiring.
3. Shu zahoti backendga faqat yangi status bilan so'rov yuboring:

```http
PUT /api/v1/task/12
Authorization: Bearer <token>
Content-Type: application/json

{
  "status": "IN_PROGRESS"
}
```

4. Optimistic update ishlating: karta darhol yangi ustunga o'tsin va ustunlardagi count yangilansin.
5. API xato qaytarsa kartani avvalgi ustun/statusga rollback qiling va toast orqali xato xabarini ko'rsating.
6. Bir ustun ichida kartalarni qayta tartiblash mumkin, ammo backendda order field yo'qligi sababli bu tartib faqat client holatida qolishini hisobga oling.
7. Noto'g'ri yoki ustun tashqarisidagi drop statusni o'zgartirmasin.
8. Touch qurilmalar va klaviatura sensorlarini ham qo'llab-quvvatlang.

Statuslar o'rtasidagi drag barcha board ustunlari uchun ishlasin:

```ts
type TaskStatus =
  | 'CREATED'
  | 'IN_PROGRESS'
  | 'COMPLETED'
  | 'CANCELLED';
```

## Holatlar va UX

- Birinchi yuklanishda skeleton kartalar ko'rsating
- API xatosida retry tugmasi bilan error state ko'rsating
- Task yo'q bo'lsa foydalanuvchini birinchi taskni yaratishga yo'naltiring
- Create/update/delete/status update natijalarini toast bilan bildiring
- Qidiruv title va message bo'yicha client-side filter qilsin
- Drag davomida qidiruv natijasi yoki board tasodifan qayta tartiblanmasin
- Barcha modallar `Escape` bilan yopilsin va focus trap ishlatsin
- Mobil qurilmada tugmalar va drag handle kamida 44x44 px touch target bo'lsin

## Kod sifati

- API turlari va UI turlarini TypeScriptda aniq yozing, `any` ishlatmang
- `api`, `features/tasks`, `components`, `pages` kabi tushunarli papka tuzilmasi yarating
- Token qo'shish, single-flight refresh va bir martalik `401` retryni markaziy API clientda bajaring
- Auth bootstrap tugamaguncha protected route bo'yicha redirect qarorini chiqarmang
- Next.js server va client auth turlarini ajrating; refresh token client type/state ichiga tushmasin
- Server javobini yagona source of truth sifatida saqlang
- Drag-and-drop status mappingni alohida, test qilinadigan funksiya qiling
- Kamida status mapping, optimistic rollback, task form, auth bootstrap va parallel `401` single-flight refresh uchun testlar yozing
- READMEga o'rnatish, `.env` va ishga tushirish buyruqlarini kiriting

## Qabul mezonlari

- Register real backend bilan ishlaydi va faqat `username` hamda `password` yuboradi
- Takroriy username uchun `409` xatosi forma ichida tushunarli ko'rsatiladi
- Muvaffaqiyatli registerdan keyin foydalanuvchi Login sahifasiga o'tadi
- Login real backend bilan ishlaydi va refresh token faqat HttpOnly cookie ichida saqlanadi
- Access token tugaganda sessiya uzilmasdan yangi access va refresh token olinadi
- Sahifa reload qilinganda `/api/auth/refresh` orqali sessiya tiklanadi
- Parallel `401` javoblarda faqat bitta refresh so'rovi yuboriladi va original requestlar bir martadan retry qilinadi
- Refresh token yaroqsiz yoki muddati o'tgan bo'lsa sessiya tozalanib Login sahifasiga o'tiladi
- Refresh token protected API uchun Bearer token sifatida ishlatilmaydi
- Logout refresh cookie, auth state va userga tegishli query cache'ni tozalaydi
- Yaratilgan task `Created` ustuniga chiqadi
- Taskni `In progress` ustuniga drag qilganda `PUT /api/v1/task/{id}` so'rovi `{ "status": "IN_PROGRESS" }` bilan yuboriladi
- Sahifa refresh qilinganda task `In progress` ustunida qoladi, ya'ni status backendda saqlangan bo'ladi
- API xatosida drag rollback ishlaydi
- CRUD amallari va barcha to'rtta status ustuni ishlaydi
- Desktop va mobil layout buzilmaydi
- Loading, empty, error va success holatlari mavjud
- Natija statik rasm emas, ishga tushadigan to'liq frontend source code bo'ladi
