<template>
  <div class="checkout-page">
    <div class="container-fluid px-lg-5 py-4">
      <div class="row g-4">
        <!-- CỘT TRÁI: THÔNG TIN VẬN CHUYỂN & HÌNH THỨC THANH TOÁN -->
        <div class="col-lg-5">
          <div class="checkout-card">
            <div class="d-flex justify-content-between align-items-center mb-4">
              <h5 class="mb-0 fw-bold">Thông tin vận chuyển</h5>
              <button type="button" @click="openAddressBook" class="btn btn-sm btn-outline-primary"><i class="fas fa-book me-1"></i> Chọn từ sổ địa chỉ</button>
            </div>
            <form class="checkout-form" @submit.prevent="validateAndPlaceOrder">
              <div class="row g-3">
                <div class="col-md-6">
                  <input type="text" class="form-control" placeholder="Họ" v-model="shippingInfo.firstName" required
                         :class="{ 'is-invalid': errors.firstName }">
                  <div v-if="errors.firstName" class="invalid-feedback">{{ errors.firstName }}</div>
                </div>
                <div class="col-md-6">
                  <input type="text" class="form-control" placeholder="Tên" v-model="shippingInfo.lastName" required
                         :class="{ 'is-invalid': errors.lastName }">
                  <div v-if="errors.lastName" class="invalid-feedback">{{ errors.lastName }}</div>
                </div>
                <div class="col-12">
                  <input type="email" class="form-control" placeholder="Email" v-model="shippingInfo.email" required
                         :class="{ 'is-invalid': errors.email }">
                  <div v-if="errors.email" class="invalid-feedback">{{ errors.email }}</div>
                </div>
                <div class="col-12">
                  <input type="text" class="form-control" placeholder="Số điện thoại" v-model="shippingInfo.phone" required
                         :class="{ 'is-invalid': errors.phone }">
                  <div v-if="errors.phone" class="invalid-feedback">{{ errors.phone }}</div>
                </div>
                <div class="col-12">
                  <input type="text" class="form-control" placeholder="Địa chỉ" v-model="shippingInfo.address" required
                         :class="{ 'is-invalid': errors.address }">
                  <div v-if="errors.address" class="invalid-feedback">{{ errors.address }}</div>
                </div>
                <div class="col-12">
                  <textarea class="form-control" rows="2" placeholder="Ghi chú (tùy chọn)" v-model="shippingInfo.notes"></textarea>
                </div>
              </div>
            </form>
          </div>

          <div class="checkout-card">
            <h5 class="mb-4 fw-bold">Hình thức thanh toán</h5>
            <div class="d-grid gap-3">
              <label v-for="method in paymentMethods" :key="method.id" class="payment-option"
                     :class="{ 'active': selectedPaymentMethod === method.id }">
                <div class="d-flex align-items-center">
                  <input type="radio" class="form-check-input" name="paymentMethod" :value="method.id" v-model="selectedPaymentMethod">
                  <img v-if="method.logo" :src="method.logo" :alt="method.name" class="payment-logo mx-3">
                  <i v-else :class="method.icon" class="fa-lg mx-3 text-muted"></i>
                  <div><strong class="d-block">{{ method.name }}</strong><small class="text-muted" v-if="method.description">{{ method.description }}</small></div>
                </div>
              </label>
            </div>
          </div>
        </div>

        <!-- CỘT PHẢI: GIỎ HÀNG & THANH TOÁN -->
        <div class="col-lg-7">
          <div class="checkout-card position-sticky" style="top: 20px;">
            <div class="d-flex justify-content-between align-items-center mb-3">
              <h5 class="fw-bold">Số lượng ({{ selectedItems.length }} sản phẩm)</h5>
              <button v-if="selectedItems.length > 0" @click="clearSelectedItems" class="btn btn-sm btn-link text-danger">Xóa tất cả</button>
            </div>
            <div class="cart-summary-list">
              <div v-if="selectedItems.length > 0">
                <div v-for="item in selectedItems" :key="item.idGHCT" class="cart-summary-item">
                  <img :src="item.imageUrl || 'https://placehold.co/150'" class="cart-summary-img" :alt="item.name">
                  <div class="cart-summary-details">
                    <h6>{{ item.name }}</h6>
                    <p>Phân loại: {{ item.mauSac }}, {{ item.kichThuoc }}</p>
                    <!-- Điều chỉnh số lượng -->
                    <div class="quantity-control mt-2 d-flex align-items-center">
                      <button class="btn btn-sm btn-outline-secondary" @click="updateItemQuantity(item, -1)" :disabled="item.soLuong <= 1">-</button>
                      <input type="number" class="form-control form-control-sm mx-2" v-model.number="item.soLuong" style="width: 60px;" min="1" @change="validateQuantity(item)">
                      <button class="btn btn-sm btn-outline-secondary" @click="updateItemQuantity(item, 1)">+</button>
                    </div>
                  </div>
                  <div class="cart-summary-price text-end">
                    <div class="fw-bold">{{ calculateItemTotal(item).toLocaleString('vi-VN') }}đ</div>
                  </div>
                </div>
              </div>
              <div v-else class="text-center text-muted p-5">
                <p>Không có sản phẩm nào được chọn.</p>
                <router-link to="/cart" class="btn btn-dark">Quay lại giỏ hàng</router-link>
              </div>
            </div>

            <div class="payment-summary mt-3">
              <div class="summary-row">
                <span>Tổng tiền sản phẩm</span>
                <span>{{ subTotal.toLocaleString('vi-VN') }}đ</span>
              </div>
              <div class="summary-row">
                <span>Phí vận chuyển</span>
                <span :class="{ 'text-success': shippingFee === 0 }">
                  {{ shippingFee === 0 ? 'Miễn phí' : formatCurrency(shippingFee) + 'đ' }}
                </span>
              </div>
              <div class="summary-row total">
                <span>Thành tiền</span>
                <span class="text-danger">{{ totalDisplay.toLocaleString('vi-VN') }}đ</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="checkout-footer">
      <div class="container-fluid px-lg-5 d-flex justify-content-between align-items-center">
        <p class="mb-0 small text-muted">Nếu bạn không hài lòng, bạn có thể trả lại sản phẩm.</p>
        <div class="d-flex align-items-center">
          <div class="me-4 text-end">
            <small class="text-muted">Tổng thanh toán:</small>
            <div class="h4 fw-bolder text-danger mb-0">{{ totalDisplay.toLocaleString('vi-VN') }}đ</div>
          </div>
          <button @click="validateAndPlaceOrder" class="btn btn-primary btn-lg" style="min-width: 200px;"
                  :disabled="selectedItems.length === 0 || isSubmitting || !selectedPaymentMethod">
            {{ isSubmitting ? 'Đang xử lý...' : 'ĐẶT HÀNG' }}
          </button>
        </div>
      </div>
    </div>

    <!-- Modal hiển thị lỗi -->
    <div class="modal fade" id="errorModal" tabindex="-1" aria-labelledby="errorModalLabel" aria-hidden="true">
      <div class="modal-dialog">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title" id="errorModalLabel">Lỗi khi đặt hàng</h5>
            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
          </div>
          <div class="modal-body">
            <p class="text-danger">{{ errorMessage }}</p>
            <ul v-if="errorDetails.length > 0" class="mb-0">
              <li v-for="(detail, index) in errorDetails" :key="index" class="text-muted">{{ detail }}</li>
            </ul>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Đóng</button>
            <button v-if="errorRequiresLogin" @click="redirectToLogin" class="btn btn-primary">Đăng nhập</button>
          </div>
        </div>
      </div>
    </div>

    <!-- Modal sổ địa chỉ -->
    <div v-if="showAddressModal" class="modal fade show d-block" tabindex="-1" style="background-color: rgba(0,0,0,0.5);">
      <div class="modal-dialog modal-lg">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title">Chọn địa chỉ từ sổ địa chỉ</h5>
            <div class="d-flex gap-2">
              <button v-if="!showAddAddressForm" @click="showAddAddress" class="btn btn-success btn-sm">
                <i class="fas fa-plus me-1"></i>Thêm địa chỉ mới
              </button>
              <button type="button" class="btn-close" @click="closeAddressModal"></button>
            </div>
          </div>
          <div class="modal-body">
            <!-- Form thêm địa chỉ mới -->
            <div v-if="showAddAddressForm" class="add-address-form mb-4">
              <div class="card">
                <div class="card-header d-flex justify-content-between align-items-center">
                  <h6 class="mb-0">Thêm địa chỉ mới</h6>
                  <button @click="hideAddAddress" class="btn btn-sm btn-outline-secondary">
                    <i class="fas fa-times"></i>
                  </button>
                </div>
                <div class="card-body">
                  <form @submit.prevent="addNewAddress">
                    <div class="row g-3">
                      <div class="col-12">
                        <label class="form-label">Địa chỉ cụ thể <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" v-model="newAddress.diaChiCuThe" 
                               placeholder="Số nhà, tên đường, tên khu phố..."
                               :class="{ 'is-invalid': addressErrors.diaChiCuThe }">
                        <div v-if="addressErrors.diaChiCuThe" class="invalid-feedback">{{ addressErrors.diaChiCuThe }}</div>
                      </div>
                      <div class="col-md-6">
                        <label class="form-label">Tỉnh/Thành phố <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" v-model="newAddress.tinhThanh" 
                               placeholder="Ví dụ: Hà Nội, TP.HCM..."
                               :class="{ 'is-invalid': addressErrors.tinhThanh }">
                        <div v-if="addressErrors.tinhThanh" class="invalid-feedback">{{ addressErrors.tinhThanh }}</div>
                      </div>
                      <div class="col-md-6">
                        <label class="form-label">Phường/Xã <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" v-model="newAddress.phuongXa" 
                               placeholder="Ví dụ: Phường 1, Xã An Phú..."
                               :class="{ 'is-invalid': addressErrors.phuongXa }">
                        <div v-if="addressErrors.phuongXa" class="invalid-feedback">{{ addressErrors.phuongXa }}</div>
                      </div>
                      <div class="col-md-6">
                        <label class="form-label">Số điện thoại <span class="text-danger">*</span></label>
                        <input type="tel" class="form-control" v-model="newAddress.soDienThoai" 
                               placeholder="0123456789"
                               :class="{ 'is-invalid': addressErrors.soDienThoai }">
                        <div v-if="addressErrors.soDienThoai" class="invalid-feedback">{{ addressErrors.soDienThoai }}</div>
                      </div>
                      <div class="col-md-6">
                        <label class="form-label">Ghi chú</label>
                        <input type="text" class="form-control" v-model="newAddress.ghiChu" 
                               placeholder="Ví dụ: Nhà riêng, Công ty...">
                      </div>
                      <div class="col-12">
                        <div class="form-check">
                          <input class="form-check-input" type="checkbox" v-model="newAddress.trangThai" id="setDefaultAddress">
                          <label class="form-check-label" for="setDefaultAddress">
                            Đặt làm địa chỉ mặc định
                          </label>
                        </div>
                      </div>
                    </div>
                    <div class="d-flex gap-2 mt-3">
                      <button type="submit" class="btn btn-primary">
                        <i class="fas fa-save me-1"></i>Lưu địa chỉ
                      </button>
                      <button type="button" @click="hideAddAddress" class="btn btn-secondary">
                        <i class="fas fa-times me-1"></i>Hủy
                      </button>
                    </div>
                  </form>
                </div>
              </div>
            </div>

            <!-- Danh sách địa chỉ hiện có -->
            <div v-if="!showAddAddressForm">
              <div v-if="addressBook.length === 0" class="text-center text-muted p-4">
                <i class="fas fa-map-marker-alt fa-3x mb-3"></i>
                <p>Bạn chưa có địa chỉ nào trong sổ địa chỉ</p>
                <p class="small">Hãy thêm địa chỉ mới để sử dụng tính năng này</p>
              </div>
              <div v-else class="row g-3">
                <div v-for="address in addressBook" :key="address.idDiaChi" class="col-md-6">
                  <div class="card h-100 address-card" :class="{ 'border-primary': selectedAddress?.idDiaChi === address.idDiaChi }">
                    <div class="card-body">
                      <div class="d-flex justify-content-between align-items-start mb-2">
                        <h6 class="card-title mb-0">{{ address.tinhThanh }}, {{ address.phuongXa }}</h6>
                        <span v-if="address.trangThai" class="badge bg-success">Mặc định</span>
                      </div>
                      <p class="card-text text-muted small mb-2">{{ address.diaChiCuThe }}</p>
                      <p v-if="address.soDienThoai" class="card-text small mb-2">
                        <i class="fas fa-phone me-1"></i>{{ address.soDienThoai }}
                      </p>
                      <p v-if="address.ghiChu" class="card-text small text-info mb-2">
                        <i class="fas fa-sticky-note me-1"></i>{{ address.ghiChu }}
                      </p>
                      <button @click="selectAddress(address)" class="btn btn-primary btn-sm w-100">
                        <i class="fas fa-check me-1"></i>Chọn địa chỉ này
                      </button>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" @click="closeAddressModal">Đóng</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue';
import { Modal } from 'bootstrap';
import { useAuthStore } from '@/stores/auth';
import { useRouter } from 'vue-router';
import { useToast } from 'vue-toastification';
import axios from 'axios';

const auth = useAuthStore();
const router = useRouter();
const toast = useToast();

const API_BASE_URL = 'http://localhost:8080';

const shippingInfo = reactive({
  firstName: '',
  lastName: '',
  phone: '',
  address: '',
  notes: '',
  email: ''
});

const errors = reactive({
  firstName: '',
  lastName: '',
  phone: '',
  address: '',
  email: ''
});

const selectedPaymentMethod = ref(null);
const selectedItems = ref([]);
const paymentMethods = ref([]);
const isSubmitting = ref(false);
const errorMessage = ref('');
const errorDetails = ref([]);
const errorRequiresLogin = ref(false);

// Sổ địa chỉ
const addressBook = ref([]);
const showAddressModal = ref(false);
const selectedAddress = ref(null);
const showAddAddressForm = ref(false);
const newAddress = reactive({
  diaChiCuThe: '',
  tinhThanh: '',
  phuongXa: '',
  soDienThoai: '',
  ghiChu: '',
  trangThai: false
});
const addressErrors = reactive({
  diaChiCuThe: '',
  tinhThanh: '',
  phuongXa: '',
  soDienThoai: ''
});

const formatCurrency = (value) => {
  if (value === null || value === undefined || Number.isNaN(Number(value))) return '0';
  return Number(value).toLocaleString('vi-VN');
};

// Tính tổng số lượng sản phẩm
const totalQuantity = computed(() => {
  if (!selectedItems.value || !Array.isArray(selectedItems.value)) {
    return 0;
  }
  return selectedItems.value.reduce((sum, item) => {
    return sum + (Number.isInteger(item.soLuong) && item.soLuong > 0 ? item.soLuong : 0);
  }, 0);
});

// Tính phí vận chuyển dựa trên tổng số lượng
const shippingFee = computed(() => {
  const qty = totalQuantity.value;
  if (qty > 10) return 0; // Miễn phí
  if (qty >= 5) return 25000; // 25,000đ
  return 20000; // 20,000đ
});

// Tải danh sách phương thức thanh toán từ backend
const loadPaymentMethods = async () => {
  try {
    console.log('loadPaymentMethods: Starting');
    const response = await axios.get(`${API_BASE_URL}/api/phuongtt`, {
      withCredentials: true
    });
    paymentMethods.value = response.data
      .filter(method => method.idPTT === 1)
      .map(method => ({
        id: method.idPTT,
        name: method.ten,
        description: 'Thanh toán khi nhận hàng',
        icon: 'fas fa-truck',
        value: method.idPTT
      }));
    if (paymentMethods.value.length > 0) {
      selectedPaymentMethod.value = paymentMethods.value[0].id;
    }
    console.log('loadPaymentMethods: Loaded', paymentMethods.value);
  } catch (err) {
    console.error('loadPaymentMethods: Error', {
      message: err.message,
      response: err.response ? {
        status: err.response.status,
        data: err.response.data
      } : null
    });
    errorMessage.value = 'Lỗi khi tải phương thức thanh toán';
    errorDetails.value = [err.response?.data?.message || err.message];
    showErrorModal();
  }
};

// Tải sổ địa chỉ từ API
const loadAddressBook = async () => {
  console.log('loadAddressBook: Starting');
  if (!auth.isAuthenticated || !auth.user?.idKH) {
    console.log('loadAddressBook: User not authenticated or idKH missing');
    return;
  }

  try {
    console.log('loadAddressBook: Fetching addresses for idKH=', auth.user.idKH);
    const response = await axios.get(`${API_BASE_URL}/api/dia-chi-khach-hang/khach-hang/${auth.user.idKH}`, {
      withCredentials: true
    });

    addressBook.value = response.data;
    console.log('loadAddressBook: Addresses loaded', addressBook.value);
  } catch (err) {
    console.error('loadAddressBook: Error', {
      message: err.message,
      response: err.response ? {
        status: err.response.status,
        data: err.response.data
      } : null
    });
    if (err.response?.status !== 404) {
      toast.error('Lỗi khi tải sổ địa chỉ: ' + (err.response?.data?.message || err.message));
    }
  }
};

// Tải thông tin khách hàng từ API
const loadCustomerInfo = async () => {
  console.log('loadCustomerInfo: Starting, auth.user', auth.user);
  if (!auth.isAuthenticated || !auth.user?.idTK) {
    console.log('loadCustomerInfo: User not authenticated or idTK missing');
    errorMessage.value = 'Vui lòng đăng nhập để tiếp tục';
    errorDetails.value = ['Bạn cần đăng nhập để tải thông tin khách hàng.'];
    errorRequiresLogin.value = true;
    showErrorModal();
    return;
  }

  try {
    console.log('loadCustomerInfo: Fetching customer info for idTK=', auth.user.idTK);
    const response = await axios.get(`${API_BASE_URL}/client/api/khachhang/byTaiKhoanId/${auth.user.idTK}`, {
      withCredentials: true
    });

    const customer = response.data;
    console.log('loadCustomerInfo: Customer data fetched', customer);

    if (customer.tenKH) {
      const nameParts = customer.tenKH.trim().split(' ');
      shippingInfo.firstName = nameParts[0] || '';
      shippingInfo.lastName = nameParts.slice(1).join(' ') || '';
    }
    shippingInfo.phone = customer.sdt || '';
    shippingInfo.address = customer.diaChiList?.[0]?.diaChiCuThe || '';
    shippingInfo.notes = customer.diaChiList?.[0]?.ghiChu || '';
    shippingInfo.email = customer.email || '';
  } catch (err) {
    console.error('loadCustomerInfo: Error', {
      message: err.message,
      response: err.response ? {
        status: err.response.status,
        data: err.response.data
      } : null
    });
    if (err.response?.status === 404) {
      console.log('loadCustomerInfo: Customer not found for idTK=', auth.user.idTK);
      toast.warning('Không tìm thấy thông tin khách hàng. Vui lòng điền thông tin vận chuyển.');
    } else if (err.response?.status === 401 || err.response?.status === 403) {
      console.log('loadCustomerInfo: Unauthorized, logging out');
      errorMessage.value = 'Phiên đăng nhập đã hết hạn';
      errorDetails.value = ['Vui lòng đăng nhập lại để tiếp tục.'];
      errorRequiresLogin.value = true;
      showErrorModal();
    } else {
      errorMessage.value = 'Lỗi khi tải thông tin khách hàng';
      errorDetails.value = [err.response?.data?.message || err.message];
      showErrorModal();
    }
  }
};

// Cập nhật số lượng sản phẩm
const updateItemQuantity = async (item, change) => {
  console.log('updateItemQuantity: Starting', { idGHCT: item.idGHCT, change });
  const newQuantity = (Number(item.soLuong) || 0) + change;

  if (newQuantity < 1) {
    toast.error('Số lượng không thể nhỏ hơn 1!');
    return;
  }

  item.soLuong = newQuantity;
  selectedItems.value = [...selectedItems.value];
  sessionStorage.setItem('selectedCheckoutItems', JSON.stringify(selectedItems.value));
  console.log('updateItemQuantity: Updated', { idGHCT: item.idGHCT, soLuong: item.soLuong, totalQuantity: totalQuantity.value, shippingFee: shippingFee.value });
  toast.success(`Đã cập nhật số lượng sản phẩm ${item.name} thành ${newQuantity}!`);
};

// Xác thực số lượng khi nhập trực tiếp
const validateQuantity = (item) => {
  console.log('validateQuantity: Starting', { idGHCT: item.idGHCT, soLuong: item.soLuong });
  if (!Number.isInteger(item.soLuong) || item.soLuong < 1) {
    toast.error('Số lượng phải là số nguyên và lớn hơn 0!');
    item.soLuong = 1;
  }
  selectedItems.value = [...selectedItems.value];
  sessionStorage.setItem('selectedCheckoutItems', JSON.stringify(selectedItems.value));
  console.log('validateQuantity: Updated', { idGHCT: item.idGHCT, soLuong: item.soLuong, totalQuantity: totalQuantity.value, shippingFee: shippingFee.value });
};

// Tính toán tổng tiền cho từng sản phẩm
const calculateItemTotal = (item) => {
  const price = Number(item.donGia) || 0;
  const qty = Number(item.soLuong) || 0;
  return price * qty;
};

// Tính toán tổng phụ (tổng giá sản phẩm)
const subTotal = computed(() => {
  return selectedItems.value.reduce((total, item) => {
    const price = Number(item.donGia) || 0;
    const qty = Number(item.soLuong) || 0;
    return total + price * qty;
  }, 0);
});

// Tính tổng tiền hiển thị (bao gồm phí giao hàng)
const totalDisplay = computed(() => {
  const finalTotal = subTotal.value + Number(shippingFee.value || 0);
  return finalTotal > 0 ? finalTotal : 0;
});

// Xóa tất cả sản phẩm
const clearSelectedItems = () => {
  console.log('clearSelectedItems: Starting');
  if (confirm('Bạn có chắc chắn muốn xóa tất cả sản phẩm?')) {
    selectedItems.value = [];
    sessionStorage.removeItem('selectedCheckoutItems');
    toast.success('Đã xóa tất cả sản phẩm!');
    router.push('/cart');
  }
};

// Xóa các chi tiết giỏ hàng đã chọn
const deleteSelectedCartItems = async (idGHCTs) => {
  console.log('deleteSelectedCartItems: Starting, idGHCTs=', idGHCTs);
  try {
    const response = await axios.delete(`${API_BASE_URL}/client/api/giohang/giohangct/batch`, {
      data: idGHCTs,
      withCredentials: true,
      headers: {
        'Content-Type': 'application/json'
      }
    });
    console.log('deleteSelectedCartItems: Response status=', response.status, ', data=', response.data);
    if (response.status === 200 || response.status === 207) {
      console.log('deleteSelectedCartItems: Successfully deleted cart items');
      return true;
    } else {
      console.error('deleteSelectedCartItems: Unexpected response status=', response.status, ', data=', response.data);
      throw new Error(`Unexpected response status: ${response.status}`);
    }
  } catch (err) {
    console.error('deleteSelectedCartItems: Error -', err);
    let errorMessage = 'Lỗi khi xóa các sản phẩm trong giỏ hàng!';
    if (err.response) {
      console.error('deleteSelectedCartItems: Response error - status=', err.response.status, ', data=', err.response.data);
      errorMessage = typeof err.response.data === 'string' ? err.response.data : `Lỗi server: ${err.response.statusText} (mã ${err.response.status})`;
      if (err.response.status === 401 || err.response.status === 403) {
        console.warn('deleteSelectedCartItems: Unauthorized or forbidden, logging out');
        auth.logout();
        router.push('/login');
        throw new Error('Unauthorized or forbidden');
      }
    } else if (err.request) {
      console.error('deleteSelectedCartItems: No response received, possible CORS or network issue');
      errorMessage = 'Lỗi mạng hoặc CORS: Không nhận được phản hồi từ server!';
    } else {
      console.error('deleteSelectedCartItems: Error setting up request -', err.message);
      errorMessage = `Lỗi thiết lập yêu cầu: ${err.message}`;
    }
    throw new Error(errorMessage);
  }
};

// Kiểm tra trạng thái giỏ hàng sau khi thanh toán
const checkCartStatusAfterOrder = async (idGHCTs) => {
  try {
    console.log('checkCartStatusAfterOrder: Checking status for', idGHCTs);
    const response = await axios.get(`${API_BASE_URL}/client/api/giohang/status/after-order`, {
      params: { idGHCTs: idGHCTs.join(',') },
      withCredentials: true
    });
    
    const status = response.data;
    console.log('checkCartStatusAfterOrder: Status', status);
    
    if (status.stillExists > 0) {
      console.warn('checkCartStatusAfterOrder: Some cart items still exist', status);
      toast.warning(`Có ${status.stillExists}/${status.totalChecked} sản phẩm không được xóa khỏi giỏ hàng. Vui lòng kiểm tra lại.`);
    } else {
      console.log('checkCartStatusAfterOrder: All cart items successfully removed');
    }
    return status;
  } catch (err) {
    console.error('checkCartStatusAfterOrder: Error checking status', err);
    return null;
  }
};

// Validate dữ liệu trước khi đặt hàng
const validateAndPlaceOrder = () => {
  console.log('validateAndPlaceOrder: Starting');
  errors.firstName = shippingInfo.firstName ? '' : 'Vui lòng nhập họ';
  errors.lastName = shippingInfo.lastName ? '' : 'Vui lòng nhập tên';
  errors.phone = shippingInfo.phone ? (/^[0-9]{10}$/.test(shippingInfo.phone) ? '' : 'Số điện thoại phải có 10 chữ số') : 'Vui lòng nhập số điện thoại';
  errors.address = shippingInfo.address ? '' : 'Vui lòng nhập địa chỉ';
  errors.email = shippingInfo.email ? (/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(shippingInfo.email) ? '' : 'Email không hợp lệ') : 'Vui lòng nhập email';
  if (!selectedPaymentMethod.value) {
    toast.error('Vui lòng chọn phương thức thanh toán!');
    return;
  }

  if (Object.values(errors).some(error => error)) {
    console.error('validateAndPlaceOrder: Validation failed', errors);
    toast.error('Vui lòng kiểm tra thông tin vận chuyển!');
    return;
  }

  placeOrder();
};

// Đặt hàng và xóa sản phẩm chi tiết trong giỏ hàng
const placeOrder = async () => {
  console.log('placeOrder: Starting', {
    selectedItems: selectedItems.value,
    shippingInfo,
    paymentMethod: selectedPaymentMethod.value,
    total: totalDisplay.value
  });

  if (!selectedItems.value.length) {
    console.error('placeOrder: Validation failed - No items', { selectedItems: selectedItems.value });
    errorMessage.value = 'Vui lòng thêm sản phẩm để đặt hàng!';
    errorDetails.value = [];
    showErrorModal();
    return;
  }

  if (!auth.isAuthenticated || !auth.user?.idTK) {
    console.error('placeOrder: Validation failed - User not authenticated', {
      isAuthenticated: auth.isAuthenticated,
      user: auth.user
    });
    errorMessage.value = 'Bạn cần đăng nhập để đặt hàng!';
    errorDetails.value = ['Vui lòng đăng nhập và thử lại.'];
    errorRequiresLogin.value = true;
    showErrorModal();
    return;
  }

  let orderData = null;
  isSubmitting.value = true;
  try {
    orderData = {
      idTK: auth.user.idTK,
      loaiHoaDon: 'Trực tuyến',
      shippingInfo: {
        firstName: shippingInfo.firstName,
        lastName: shippingInfo.lastName,
        phone: shippingInfo.phone,
        address: shippingInfo.address,
        notes: shippingInfo.notes || '',
        email: shippingInfo.email
      },
      paymentMethod: paymentMethods.value.find(method => method.id === selectedPaymentMethod.value)?.value,
      total: totalDisplay.value,
      shippingFee: shippingFee.value,
      items: selectedItems.value.map(item => ({
        idGHCT: (typeof item.idGHCT === 'number' || item.idGHCT === null) ? item.idGHCT : null,
        idSPCT: item.idSPCT,
        soLuong: item.soLuong,
        donGia: Number(item.donGia)
      }))
    };

    // Kiểm tra dữ liệu trước khi gửi
    if (!orderData.paymentMethod) {
      errorMessage.value = 'Phương thức thanh toán không hợp lệ!';
      errorDetails.value = ['Vui lòng chọn lại phương thức thanh toán.'];
      showErrorModal();
      return;
    }

    // Kiểm tra giá trị số
    if (isNaN(orderData.total) || orderData.items.some(item => isNaN(item.donGia) || item.soLuong <= 0)) {
      console.error('placeOrder: Invalid numeric values', { orderData });
      errorMessage.value = 'Giá trị đơn hàng hoặc sản phẩm không hợp lệ!';
      errorDetails.value = ['Vui lòng kiểm tra giá trị đơn hàng và số lượng sản phẩm.'];
      showErrorModal();
      return;
    }

    // Kiểm tra tổng tiền
    const calculatedTotal = orderData.items.reduce((sum, item) => sum + item.donGia * item.soLuong, 0) + shippingFee.value;
    if (Math.abs(calculatedTotal - orderData.total) > 1) {
      console.error('placeOrder: Total mismatch', { calculatedTotal, sentTotal: orderData.total });
      errorMessage.value = 'Tổng tiền không khớp!';
      errorDetails.value = ['Vui lòng kiểm tra lại tổng tiền.'];
      showErrorModal();
      return;
    }

    console.log('placeOrder: Sending order data to API', {
      url: `${API_BASE_URL}/client/api/hoadon`,
      orderData: JSON.stringify(orderData, null, 2)
    });

    const response = await axios.post(`${API_BASE_URL}/client/api/hoadon`, orderData, {
      withCredentials: true
    });

    console.log('placeOrder: Order placed successfully', {
      responseData: response.data,
      status: response.status,
      statusText: response.statusText
    });

    // Xóa các chi tiết giỏ hàng đã chọn
    const idGHCTs = orderData.items.map(item => item.idGHCT);
    try {
      console.log('placeOrder: Attempting to delete cart items', idGHCTs);
      await deleteSelectedCartItems(idGHCTs);
      console.log('placeOrder: Successfully deleted cart items');
      
      // Kiểm tra trạng thái giỏ hàng sau khi xóa
      const status = await checkCartStatusAfterOrder(idGHCTs);
      if (status && status.stillExists > 0) {
        console.warn('placeOrder: Some cart items were not deleted', status);
        toast.warning(`Có ${status.stillExists}/${status.totalChecked} sản phẩm không được xóa khỏi giỏ hàng. Vui lòng kiểm tra lại.`);
      } else {
        console.log('placeOrder: All cart items successfully deleted');
      }
    } catch (err) {
      console.error('placeOrder: Error deleting cart items', err);
      toast.warning('Đơn hàng đã được đặt, nhưng có lỗi khi xóa sản phẩm khỏi giỏ hàng: ' + err.message);
    }

    toast.success('Đặt hàng thành công!');
    sessionStorage.removeItem('selectedCheckoutItems');
    selectedItems.value = [];
    router.push('/order-success');
  } catch (err) {
    console.error('placeOrder: Error placing order', {
      message: err.message,
      stack: err.stack,
      response: err.response ? {
        status: err.response.status,
        statusText: err.response.statusText,
        data: err.response.data,
        headers: err.response.headers
      } : null,
      requestData: {
        url: `${API_BASE_URL}/client/api/hoadon`,
        orderData: orderData ? JSON.stringify(orderData, null, 2) : 'Not defined'
      }
    });

    errorMessage.value = 'Lỗi khi đặt hàng';
    errorDetails.value = [];
    errorRequiresLogin.value = false;

    if (err.response) {
      errorMessage.value = err.response.data?.message || err.response.statusText;
      if (err.response.status === 400) {
        errorMessage.value = 'Dữ liệu không hợp lệ!';
        errorDetails.value = err.response.data?.details || [err.response.data?.message || 'Vui lòng kiểm tra thông tin đơn hàng.'];
      } else if (err.response.status === 401 || err.response.status === 403) {
        errorMessage.value = 'Bạn cần đăng nhập lại để tiếp tục!';
        errorDetails.value = ['Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.'];
        errorRequiresLogin.value = true;
      } else {
        errorDetails.value = ['Lỗi server: ' + (err.response.data?.message || err.response.statusText)];
      }
    } else if (err.request) {
      errorMessage.value = 'Không thể kết nối đến server!';
      errorDetails.value = ['Vui lòng kiểm tra kết nối mạng và thử lại.'];
    } else {
      errorMessage.value = err.message;
      errorDetails.value = ['Lỗi không xác định. Vui lòng thử lại sau.'];
    }
    showErrorModal();
  } finally {
    isSubmitting.value = false;
  }
};

// Hiển thị modal lỗi
const showErrorModal = () => {
  if (errorModalInstance) {
    errorModalInstance.show();
  } else {
    console.error('showErrorModal: errorModalInstance is not initialized');
    toast.error(errorMessage.value);
  }
};

// Chuyển hướng đến trang đăng nhập
const redirectToLogin = () => {
  auth.logout();
  router.push('/login');
  errorModalInstance.hide();
};

// Mở modal sổ địa chỉ
const openAddressBook = () => {
  showAddressModal.value = true;
  loadAddressBook();
};

// Chọn địa chỉ từ sổ địa chỉ
const selectAddress = (address) => {
  selectedAddress.value = address;
  shippingInfo.address = address.diaChiCuThe;
  shippingInfo.notes = address.ghiChu || '';
  showAddressModal.value = false;
  toast.success('Đã chọn địa chỉ từ sổ địa chỉ');
};

// Đóng modal sổ địa chỉ
const closeAddressModal = () => {
  showAddressModal.value = false;
  selectedAddress.value = null;
  showAddAddressForm.value = false;
  resetNewAddressForm();
};

// Reset form thêm địa chỉ mới
const resetNewAddressForm = () => {
  newAddress.diaChiCuThe = '';
  newAddress.tinhThanh = '';
  newAddress.phuongXa = '';
  newAddress.soDienThoai = '';
  newAddress.ghiChu = '';
  newAddress.trangThai = false;
  
  Object.keys(addressErrors).forEach(key => {
    addressErrors[key] = '';
  });
};

// Hiển thị form thêm địa chỉ mới
const showAddAddress = () => {
  showAddAddressForm.value = true;
  resetNewAddressForm();
};

// Ẩn form thêm địa chỉ mới
const hideAddAddress = () => {
  showAddAddressForm.value = false;
  resetNewAddressForm();
};

// Validate form thêm địa chỉ
const validateNewAddress = () => {
  let isValid = true;
  
  addressErrors.diaChiCuThe = newAddress.diaChiCuThe.trim() ? '' : 'Địa chỉ cụ thể không được để trống';
  addressErrors.tinhThanh = newAddress.tinhThanh.trim() ? '' : 'Tỉnh/thành không được để trống';
  addressErrors.phuongXa = newAddress.phuongXa.trim() ? '' : 'Phường/xã không được để trống';
  addressErrors.soDienThoai = newAddress.soDienThoai.trim() ? 
    (/^[0-9]{10}$/.test(newAddress.soDienThoai) ? '' : 'Số điện thoại phải có 10 chữ số') : 
    'Số điện thoại không được để trống';
  
  if (Object.values(addressErrors).some(error => error)) {
    isValid = false;
  }
  
  return isValid;
};

// Thêm địa chỉ mới
const addNewAddress = async () => {
  console.log('addNewAddress: Starting');
  
  if (!validateNewAddress()) {
    toast.error('Vui lòng kiểm tra thông tin địa chỉ!');
    return;
  }
  
  if (!auth.isAuthenticated || !auth.user?.idKH) {
    toast.error('Vui lòng đăng nhập để thêm địa chỉ!');
    return;
  }
  
  try {
    const addressData = {
      idKH: auth.user.idKH,
      diaChiCuThe: newAddress.diaChiCuThe.trim(),
      tinhThanh: newAddress.tinhThanh.trim(),
      phuongXa: newAddress.phuongXa.trim(),
      soDienThoai: newAddress.soDienThoai.trim(),
      ghiChu: newAddress.ghiChu.trim(),
      trangThai: newAddress.trangThai
    };
    
    console.log('addNewAddress: Sending data', addressData);
    const response = await axios.post(`${API_BASE_URL}/api/dia-chi-khach-hang`, addressData, {
      withCredentials: true,
      headers: { 'Content-Type': 'application/json' }
    });
    
    console.log('addNewAddress: Success', response.data);
    toast.success('Thêm địa chỉ mới thành công!');
    
    await loadAddressBook();
    hideAddAddress();
  } catch (err) {
    console.error('addNewAddress: Error', {
      message: err.message,
      response: err.response ? {
        status: err.response.status,
        data: err.response.data
      } : null
    });
    
    let errorMessage = 'Lỗi khi thêm địa chỉ mới!';
    if (err.response?.data?.message) {
      errorMessage = err.response.data.message;
    } else if (err.response?.status === 401 || err.response?.status === 403) {
      errorMessage = 'Vui lòng đăng nhập lại!';
    }
    
    toast.error(errorMessage);
  }
};

onMounted(async () => {
  console.log('onMounted: Initializing CheckoutPage, auth.user', auth.user);

  const errorModalElement = document.getElementById('errorModal');
  if (errorModalElement) {
    errorModalInstance = new Modal(errorModalElement);
    console.log('onMounted: errorModalInstance initialized');
  } else {
    console.error('onMounted: errorModal element not found');
    toast.error('Lỗi khi khởi tạo modal lỗi!');
  }

  const storedItems = sessionStorage.getItem('selectedCheckoutItems');
  console.log('onMounted: Stored items from sessionStorage', storedItems);

  if (storedItems) {
    try {
      const parsedItems = JSON.parse(storedItems);
      selectedItems.value = Array.isArray(parsedItems) ? parsedItems.filter(item => 
        item && 
        Number.isInteger(item.soLuong) && item.soLuong > 0 && 
        typeof item.donGia === 'number' && item.donGia >= 0 &&
        item.idSPCT
      ) : [];
      
      if (selectedItems.value.length === 0) {
        console.log('onMounted: No valid items after filtering, redirecting to /cart');
        toast.error('Không tìm thấy sản phẩm hợp lệ trong giỏ hàng.');
        router.push('/cart');
        return;
      }

      console.log('onMounted: Loaded and filtered selectedItems', selectedItems.value);
      console.log('onMounted: totalQuantity', totalQuantity.value, 'shippingFee', shippingFee.value);
      sessionStorage.setItem('selectedCheckoutItems', JSON.stringify(selectedItems.value));
    } catch (err) {
      console.error('onMounted: Error parsing selectedCheckoutItems', {
        message: err.message,
        stack: err.stack
      });
      toast.error('Lỗi khi tải sản phẩm từ giỏ hàng!');
      router.push('/cart');
      return;
    }
  } else {
    console.log('onMounted: No selected items found, redirecting to /cart');
    toast.error('Không tìm thấy sản phẩm nào được chọn.');
    router.push('/cart');
    return;
  }

  await Promise.all([loadPaymentMethods(), loadCustomerInfo()]);
  await loadAddressBook();
});

onUnmounted(() => {
  console.log('onUnmounted: Disposing modal instances');
  if (errorModalInstance) {
    errorModalInstance.dispose();
  }
});

let errorModalInstance = null;
</script>

<style scoped>
.quantity-control .form-control {
  text-align: center;
}
.quantity-control .btn {
  width: 30px;
  height: 30px;
  padding: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}
.cart-summary-item {
  display: flex;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #eee;
}
.cart-summary-img {
  width: 80px;
  height: 80px;
  object-fit: cover;
  margin-right: 15px;
}
.cart-summary-details {
  flex-grow: 1;
}
.cart-summary-price {
  min-width: 150px;
}

.checkout-page {
  background-color: #f8f9fa;
}
.checkout-card {
  background: #fff;
  border-radius: 0.5rem;
  padding: 1.5rem;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}
.cart-summary-list {
  max-height: 45vh;
  overflow-y: auto;
}
.cart-summary-item {
  display: flex;
  align-items: center;
  padding: 1rem 0;
  border-bottom: 1px solid #e9ecef;
}
.cart-summary-img {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 0.25rem;
  margin-right: 1rem;
}
.cart-summary-details {
  flex-grow: 1;
}
.payment-option {
  padding: 1rem;
  border: 1px solid #e9ecef;
  border-radius: 0.5rem;
  cursor: pointer;
}
.payment-option.active {
  border-color: var(--bs-primary);
  background-color: #f8f9fa;
}
.payment-logo {
  width: 40px;
  height: 40px;
}
.checkout-summary-box {
  background: #f8f9fa;
  padding: 1rem;
  border-radius: 0.5rem;
}
.payment-summary .summary-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 0.5rem;
}
.payment-summary .total {
  font-weight: bold;
  font-size: 1.2rem;
}
.checkout-footer {
  background: #fff;
  border-top: 1px solid #e9ecef;
  padding: 1rem 0;
  position: sticky;
  bottom: 0;
}
.voucher-selection {
  max-width: 300px;
}

.address-card {
  cursor: pointer;
  transition: all 0.3s ease;
}

.address-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.address-card.border-primary {
  border-color: var(--bs-primary) !important;
  box-shadow: 0 0 0 0.2rem rgba(13, 110, 253, 0.25);
}

.add-address-form .card {
  border: 2px dashed #dee2e6;
  background-color: #f8f9fa;
}

.add-address-form .card-header {
  background-color: #e9ecef;
  border-bottom: 1px solid #dee2e6;
}

.add-address-form .form-label {
  font-weight: 600;
  color: #495057;
}

.add-address-form .form-control:focus {
  border-color: var(--bs-primary);
  box-shadow: 0 0 0 0.2rem rgba(13, 110, 253, 0.25);
}
</style>