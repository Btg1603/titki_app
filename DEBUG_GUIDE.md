# 🔍 DEBUG GUIDE - Fix Dữ Liệu Không Hiển Thị

## 🚨 Nguyên Nhân Có Thể

1. **API Server chưa chạy** - Backend server chưa khởi động
2. **BASE_URL sai** - URL backend không đúng trong build.gradle
3. **Network không kết nối** - Device/Emulator không có kết nối internet
4. **API endpoint sai** - Server không có endpoint tương ứng
5. **CORS hoặc Authentication** - Server từ chối request
6. **JSON parsing error** - Dữ liệu trả về không match model

---

## ✅ Bước 1: Kiểm tra Backend Server

### Là Backend server đang chạy?

```bash
# Nếu dùng Node.js backend TikiShop
cd WebService-TikiShop
npm run dev

# Kiểm tra server có chạy:
curl http://localhost:3000/api/products
```

**Kết quả mong đợi:**
```json
{
  "items": [
    { "id": "...", "name": "...", "price": ... },
    ...
  ],
  "total": 100,
  "page": 1
}
```

---

## ✅ Bước 2: Kiểm tra BASE_URL

### Mở file `app/build.gradle`

**Dòng hiện tại (khoảng dòng 19):**
```gradle
buildConfigField "String", "BASE_URL", '"http://10.0.2.2:3000"'
```

### Tùy thuộc vào thiết bị, sửa như sau:

#### Nếu dùng **Android Emulator**:
```gradle
// Đúng: 10.0.2.2 là gateway của emulator
buildConfigField "String", "BASE_URL", '"http://10.0.2.2:3000"'
```

#### Nếu dùng **Physical Device trên LAN**:
```gradle
// Thay YOUR_PC_IP bằng IP thực tế (ví dụ: 192.168.1.100)
buildConfigField "String", "BASE_URL", '"http://YOUR_PC_IP:3000"'
```

#### Nếu dùng **Android Studio Emulator trên Windows**:
```gradle
// Hoặc dùng localhost
buildConfigField "String", "BASE_URL", '"http://localhost:3000"'
```

### Tìm IP của PC:

**Windows (Command Prompt/PowerShell):**
```bash
ipconfig
# Tìm dòng "IPv4 Address: 192.168.x.x"
```

**Hoặc:**
```bash
ping YOUR_COMPUTER_NAME.local
```

---

## ✅ Bước 3: Rebuild và chạy lại App

```bash
cd D:\Code Mobile App\tiki_app

# Clean và rebuild
.\gradlew.bat clean build

# Hoặc từ Android Studio
# Build > Make Project
```

---

## ✅ Bước 4: Kiểm tra Network Connectivity

### Xem Logcat để debug

**Android Studio:**
1. Mở `View > Tool Windows > Logcat`
2. Tìm log từ app bằng filter: `TikiApp` hoặc `ApiClient`
3. Cần thấy:

```
D/TikiApp: HomeFragment created
D/TikiApp: Loading home data...
I/ApiClient: Retrofit instance created with base URL: http://10.0.2.2:3000
D/TikiApp: Request POST /api/products
D/TikiApp: Response OK: 200
D/TikiApp: Products loaded: 10
```

**Nếu thấy lỗi:**
```
E/ApiClient: java.net.UnknownHostException: 10.0.2.2
E/ApiClient: java.net.ConnectException: refused
```

→ **BASE_URL sai hoặc server không chạy**

---

## ✅ Bước 5: Test API từ Emulator

### Mở Terminal trong Android Studio

```bash
# Connect đến emulator
adb shell

# Test kết nối đến server (từ emulator)
curl http://10.0.2.2:3000/api/products

# Hoặc kiểm tra DNS
ping 10.0.2.2
```

---

## ✅ Bước 6: Xác Minh Các Thành Phần

### Kiểm tra Fragment Components

**HomeFragment phải có:**
```java
✅ viewModel.loadHomeData()  // Được gọi trong onViewCreated
✅ adapter.submitList(products)  // Nhận dữ liệu từ ViewModel
✅ rvProducts.setAdapter(adapter)  // RecyclerView đã set adapter
```

**ProductAdapter phải có:**
```java
✅ onBindViewHolder()  // Bind data đúng
✅ itemView.setOnClickListener()  // Xử lý click
✅ Glide.with().load()  // Load image
```

### Kiểm tra Layout

**item_product.xml phải có:**
```xml
✅ android:id="@+id/iv_product_image"     // Image
✅ android:id="@+id/tv_product_name"      // Name  
✅ android:id="@+id/tv_product_price"     // Price
✅ android:id="@+id/tv_rating"            // Rating
✅ android:id="@+id/tv_sold"              // Sold count
```

---

## 🔧 Quick Fix Checklist

- [ ] Backend server đang chạy trên port 3000
- [ ] BASE_URL đúng trong build.gradle
- [ ] Rebuild project (`.\gradlew.bat clean build`)
- [ ] Xóa app cũ và cài lại
- [ ] Kiểm tra Logcat không có lỗi network
- [ ] Device/Emulator có kết nối internet
- [ ] Firewall cho phép port 3000

---

## 📊 Expected Logs (Tất cả OK)

```
D/TikiApp: HomeFragment created
D/TikiApp: Loading home data...
D/TikiApp: HomeViewModel initialized
I/ApiClient: Retrofit instance created with base URL: http://10.0.2.2:3000
D/ApiClient: Authorization header added
D/TikiApp: Categories loaded: 5
D/TikiApp: Products loaded: 20
I/ProductAdapter: onBindViewHolder position: 0
I/ProductAdapter: onBindViewHolder position: 1
...
```

---

## 🐛 Common Errors

### Error 1: "UnknownHostException"
```
java.net.UnknownHostException: 10.0.2.2
```
**Nguyên nhân:** Không thể kết nối đến server
**Fix:** 
- Kiểm tra server có chạy
- Kiểm tra BASE_URL
- Kiểm tra emulator network settings

### Error 2: "ConnectException: refused"
```
java.net.ConnectException: Connection refused
```
**Nguyên nhân:** Server không chạy trên port 3000
**Fix:**
- Chạy: `npm run dev` ở backend
- Kiểm tra port: `netstat -an | find ":3000"`

### Error 3: "SocketTimeoutException"
```
java.net.SocketTimeoutException: timeout
```
**Nguyên nhân:** Server chậm hoặc không phản hồi
**Fix:**
- Kiểm tra server logs
- Kiểm tra database connection
- Tăng timeout value trong ApiClient

### Error 4: "SSLHandshakeException"
```
javax.net.ssl.SSLHandshakeException
```
**Nguyên nhân:** HTTPS không được cấu hình đúng
**Fix:**
- Dùng HTTP cho dev
- Update `usesCleartextTraffic="true"` ở AndroidManifest.xml

---

## 🚀 Testing with Mock Data (Nếu server chưa sẵn sàng)

Thêm mock data tạm thời vào HomeViewModel:

```java
// Trong HomeViewModel.loadHomeData()
List<Product> mockProducts = new ArrayList<>();
mockProducts.add(new Product(
    "1", "iPhone 13", 15000000, null, 
    "https://via.placeholder.com/200", 
    4.5f, 1000, 500, "phone", "Apple", null
));
products.setValue(mockProducts);
```

---

## 📞 Still Not Working?

**Kiểm tra:**
1. `adb logcat -s TikiApp` - Xem tất cả logs từ app
2. `adb logcat -s ApiClient` - Xem network logs
3. Inspect network requests bằng Android Studio Network Profiler
4. Kiểm tra database migrations đã chạy hay chưa ở backend

---

## 📝 Notes

- **Emulator:** Dùng `http://10.0.2.2:PORT` (không phải `localhost`)
- **Device:** Dùng `http://LAPTOP_IP:PORT` trên cùng LAN
- **Production:** Dùng HTTPS endpoint
- Rebuild app mỗi khi thay BASE_URL
- Clear app data nếu vẫn thấy stale cache

