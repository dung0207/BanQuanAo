<template>
  <div class="ban-hang-tai-quay container-fluid py-4">
    <div class="card shadow-sm">
      <div class="card-body">
        <!-- Header -->
        <div class="d-flex justify-content-between align-items-center mb-4">
          <h2 class="mb-0">Bán hàng</h2>
          <button
            type="button"
            class="btn btn-primary"
            :disabled="hoaDons.length >= 5"
            @click="taoHoaDon"
          >
            <i class="bi bi-plus"></i> Tạo đơn hàng
          </button>
        </div>

        <!-- No data state -->
        <div v-if="hoaDons.length === 0" class="text-center py-5 bg-light rounded">
          <p class="mb-0">Chưa có đơn hàng nào</p>
        </div>

        <!-- Tabs for invoices -->
        <div v-else>
          <ul class="nav nav-tabs mb-3">
            <li v-if="hoaDons && hoaDons.length" class="nav-item" v-for="(hd, idx) in hoaDons" :key="hd.maHoaDon">
              <a
                class="nav-link d-flex align-items-center"
                :class="{ active: tabActive === hd.maHoaDon }"
                :href="`#pane-${hd.maHoaDon}`"
                data-bs-toggle="tab"
                @click="tabActive = hd.maHoaDon"
              >
                Đơn hàng {{ idx + 1 }} - {{ hd.maHoaDon }}
              </a>
            </li>
          </ul>

          <div class="tab-content">
            <div
              v-if="hoaDons && hoaDons.length"
              v-for="hd in hoaDons"
              :key="hd.maHoaDon"
              :id="`pane-${hd.maHoaDon}`"
              class="tab-pane fade"
              :class="{ show: tabActive === hd.maHoaDon, active: tabActive === hd.maHoaDon }"
            >
              <div class="row">
                <!-- Left side - Product actions and list -->
                <div class="col-lg-9 mb-4 mb-lg-0">
                  <div class="card h-100">
                    <div class="card-body">
                      <div class="d-flex gap-2 mb-3">
                        <button
                          type="button"
                          class="btn btn-success btn-sm"
                          @click="showChonSanPham(hd)"
                        >
                          <i class="bi bi-plus-circle"></i> Thêm sản phẩm
                        </button>
                        <button
                          type="button"
                          class="btn btn-danger btn-sm"
                          @click="xoaHoaDon(hd)"
                        >
                          <i class="bi bi-trash"></i> Xóa hóa đơn
                        </button>
                      </div>

                      <!-- Product section -->
                      <h5 class="card-title">Giỏ hàng</h5>
                      <div class="table-responsive" style="max-height: 400px;">
                        <div v-if="!hd.sanPhams || hd.sanPhams.length === 0" class="text-center py-5 bg-light rounded">
                          <p class="mb-0">Chưa có sản phẩm nào</p>
                        </div>
                        <table v-else class="table table-striped table-hover">
                          <thead>
                            <tr>
                              <th>Ảnh</th>
                              <th>Thông tin sản phẩm</th>
                              <th>Giá bán</th>
                              <th>Số lượng</th>
                              <th>Thành tiền</th>
                              <th>Xóa</th>
                            </tr>
                          </thead>
                          <tbody>
                            <tr v-for="sp in hd.sanPhams" :key="sp.id">
                              <td>
                                <img :src="sp.anhGiay" alt="Ảnh" class="img-fluid rounded" style="width: 60px; height: 60px; object-fit: cover;" />
                              </td>
                              <td>
                                <div class="fw-bold text-primary">{{ sp.tenGiay }}</div>
                                <div class="small text-muted">
                                  Size: {{ sp.tenKichThuoc }} <br> Màu: {{ sp.tenMauSac }}
                                </div>
                              </td>
                              <td>
                                <span class="fw-bold text-danger">{{ sp.giaBan != null ? sp.giaBan.toLocaleString() : '0' }} VND</span>
                              </td>
                              <td>
                                <div v-if="sp && sp.soLuong != null && sp.soLuongTonKho != null" class="d-flex align-items-center">
                                  <button
                                    class="btn btn-outline-secondary btn-sm me-2"
                                    :disabled="sp.soLuong <= 1 || isActionDisabled"
                                    @click="giamSoLuong(sp, hd)"
                                  >
                                    <i class="bi bi-dash"></i>
                                  </button>
                                  <span class="mx-2">{{ sp.soLuong }}</span>
                                  <button
                                    class="btn btn-outline-secondary btn-sm ms-2"
                                    :disabled="sp.soLuongTonKho == 0 || isActionDisabled"
                                    @click="tangSoLuong(sp, hd)"
                                  >
                                    <i class="bi bi-plus"></i>
                                  </button>
                                </div>
                                <small v-if="sp && sp.soLuongTonKho == 0" class="text-danger">Vượt quá tồn kho!</small>
                                <small v-else-if="sp" class="text-muted">Tồn kho: {{ sp.soLuongTonKho }}</small>
                              </td>
                              <td>
                                <span class="fw-bold text-primary">{{ sp.thanhTien != null ? sp.thanhTien.toLocaleString() : '0' }} VND</span>
                              </td>
                              <td>
                                <button
                                  type="button"
                                  class="btn btn-danger btn-sm"
                                  @click="xoaSanPham(hd, sp)"
                                >
                                  <i class="bi bi-trash"></i>
                                </button>
                              </td>
                            </tr>
                          </tbody>
                        </table>
                      </div>
                    </div>
                  </div>
                </div>

                <!-- Right side - Customer info and payment -->
                <div class="col-lg-3">
                  <div class="card h-100">
                    <div class="card-body">
                      <!-- Customer section -->
                      <h5 class="card-title">
                        <i class="bi bi-person-circle me-2 text-primary"></i>
                        Thông tin khách hàng
                      </h5>
                      <div class="mb-3">
                        <label class="form-label">Tên khách hàng</label>
                        <div class="input-group">
                            <input
                                v-model="hd.khachHang"
                                type="text"
                                class="form-control"
                                placeholder="Khách lẻ"
                                readonly
                            />
                            <button
                                type="button"
                                class="btn btn-primary btn-sm"
                                @click="showCustomerModal(hd)"
                            >
                                <i class="bi bi-person-plus me-1"></i> Chọn
                            </button>
                        </div>
                      </div>

                      <div class="mb-3 d-flex align-items-center justify-content-between">
                          <label class="form-label mb-0">
                              <i class="bi bi-truck me-2"></i> Giao hàng
                          </label>
                          <div class="modern-switch">
                              <input
                                  type="checkbox"
                                  role="switch"
                                  id="shippingSwitch"
                                  v-model="hd.isShipping" 
                                  @change="handleShippingToggle(hd)" />
                              <label for="shippingSwitch"></label>
                          </div>
                      </div>
                      <!-- Payment summary -->
                      <h5 class="card-title">Tổng kết thanh toán</h5>
                      <div class="mb-3">
                        <div class="d-flex justify-content-between mb-2">
                          <span>Tổng tiền hàng</span>
                          <span>{{ tinhTienHang(hd).toLocaleString() }} VND</span>
                        </div>
                        <div class="d-flex justify-content-between mb-2">
                          <span>Tiền vận chuyển</span>
                          <span>{{tinhTienShip(hd).toLocaleString()}} VND</span>
                        </div>
                        <hr class="my-2">
                        <div class="bg-light p-3 rounded mb-3">
                          <div class="d-flex justify-content-between">
                            <span class="fw-bold">Tổng tiền hàng</span>
                            <span class="fw-bold text-danger">{{ tongTienHang(hd).toLocaleString() }} VND</span>
                          </div>
                        </div>
                        <hr class="my-2">
                        <div class="d-flex justify-content-between mb-2">
                          <span class="fw-bold">Tiền khách phải trả</span>
                          <span class="fw-bold text-danger">{{ tinhTongTien(hd).toLocaleString() }} VND</span>
                        </div>
                      </div>
                      <div class="mb-3">
                        <div class="d-flex justify-content-between mb-2 align-items-center">
                          <button
                            type="button"
                            class="btn btn-warning btn-sm"
                            :disabled="!hd.sanPhams || hd.sanPhams.length === 0"
                            @click="openThanhToan(hd)"
                          >
                            Phương thức thanh toán
                          </button>
                          <span v-if="hd.trangThai === 'DA_THANH_TOAN' && hd.thanhToan && hd.thanhToan.soTien > 0" class="text-primary">
                            {{ Number(hd.thanhToan.soTien).toLocaleString('vi-VN') }} VND
                            <i :class="hd.thanhToan.phuongThuc === 'MOMO' ? 'bi bi-qr-code' : 'bi bi-cash'" class="ms-2"></i>
                            <span v-if="hd.thanhToan.maGiaoDich" class="text-muted ms-1">({{ hd.thanhToan.maGiaoDich }})</span>
                          </span>
                          <span v-else-if="hd.trangThai === 'DA_THANH_TOAN'" class="text-warning">
                            Thông tin thanh toán không hợp lệ
                          </span>
                          <span v-else>Chưa thanh toán</span>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Modal Chọn Sản Phẩm -->
    <div v-if="productSearchModal" class="modal fade show d-block" tabindex="-1" style="background: rgba(0,0,0,0.6);">
      <div class="modal-dialog modal-xl">
        <div class="modal-content">
          <div class="modal-header bg-primary text-white">
            <h5 class="modal-title">Tìm kiếm sản phẩm</h5>
            <button type="button" class="btn-close btn-close-white" @click="productSearchModal = false"></button>
          </div>
          <div class="modal-body">
            <!-- Search bar -->
            <div class="input-group mb-3">
              <span class="input-group-text"><i class="bi bi-search"></i></span>
              <input
                v-model="productSearchQuery"
                type="text"
                class="form-control"
                placeholder="Tìm kiếm theo tên hoặc mã sản phẩm..."
                @input="debouncedSearchProducts"
              />
            </div>

            <!-- Filters -->
            <div class="row g-3 mb-3">
              <div class="col-md-3">
                <select v-model="selectedCategory" class="form-select" @change="debouncedSearchProducts">
                  <option value="" disabled>Chọn danh mục</option>
                  <option v-for="cat in categories" :key="cat.value" :value="cat.value">{{ cat.label }}</option>
                </select>
              </div>
              <div class="col-md-3">
                <select v-model="selectedBrand" class="form-select" @change="debouncedSearchProducts">
                  <option value="" disabled>Chọn thương hiệu</option>
                  <option v-for="brand in brands" :key="brand.value" :value="brand.value">{{ brand.label }}</option>
                </select>
              </div>
              <div class="col-md-3">
                <select v-model="selectedMaterial" class="form-select" @change="debouncedSearchProducts">
                  <option value="" disabled>Chọn chất liệu</option>
                  <option v-for="material in materials" :key="material.value" :value="material.value">{{ material.label }}</option>
                </select>
              </div>
            </div>

            <!-- Product table -->
            <div class="table-responsive" v-loading="productLoading">
              <table class="table table-striped table-hover">
                <thead>
                  <tr>
                    <th>Tên sản phẩm</th>
                    <th>Mã SP</th>
                    <th>Danh mục</th>
                    <th>Thương hiệu</th>
                    <th>Chất liệu</th>
                    <th>Số lượng</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-if="listSanPham.content && listSanPham.content.length" v-for="row in listSanPham.content" :key="row.id" @click="chonSanPham(row)">
                    <td>{{ row.tenSP }}</td>
                    <td>{{ row.maSPCT }}</td>
                    <td>{{ row.tenDanhMuc }}</td>
                    <td>{{ row.tenThuongHieu }}</td>
                    <td>{{ row.tenChatLieu }}</td>
                    <td>{{ row.soLuongTonKho }}</td>
                  </tr>
                </tbody>
              </table>
            </div>

            <!-- Pagination -->
            <nav class="mt-3">
              <ul class="pagination justify-content-center">
                <li class="page-item" :class="{ disabled: listSanPham.number === 0 }">
                  <button class="page-link" @click="onProductPageChange(listSanPham.number)">Trước</button>
                </li>
                <li class="page-item">
                  <span class="page-link">{{ listSanPham.number + 1 }} / {{ Math.ceil(listSanPham.totalElements / listSanPham.size) }}</span>
                </li>
                <li class="page-item" :class="{ disabled: listSanPham.number + 1 >= Math.ceil(listSanPham.totalElements / listSanPham.size) }">
                  <button class="page-link" @click="onProductPageChange(listSanPham.number + 2)">Sau</button>
                </li>
                <li class="page-item disabled">
                  <span class="page-link">Tổng: {{ listSanPham.totalElements }}</span>
                </li>
              </ul>
            </nav>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" @click="productSearchModal = false">Đóng</button>
            <button type="button" class="btn btn-primary" @click="taiLaiDanhSachSanPham">
              <i class="bi bi-arrow-clockwise"></i> Tải lại
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Modal Chọn Sản Phẩm Chi Tiết -->
    <div v-if="productDetailModal" class="modal fade show d-block" tabindex="-1" style="background: rgba(0,0,0,0.6);">
      <div class="modal-dialog modal-xl">
        <div class="modal-content">
          <div class="modal-header bg-info text-white">
            <h5 class="modal-title">Chọn sản phẩm chi tiết - {{ selectedSanPham?.tenSP }}</h5>
            <button type="button" class="btn-close btn-close-white" @click="productDetailModal = false"></button>
          </div>
          <div class="modal-body">
            <div class="table-responsive" v-loading="productLoading">
              <table class="table table-striped table-hover">
                <thead>
                  <tr>
                    <th>Ảnh</th>
                    <th>Tên sản phẩm</th>
                    <th>Mã SPCT</th>
                    <th>Màu sắc</th>
                    <th>Kích thước</th>
                    <th>Giá</th>
                    <th>Tồn kho</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-if="listSanPhamChiTiet.content && listSanPhamChiTiet.content.length" v-for="row in listSanPhamChiTiet.content" :key="row.id" @click="chonSanPhamChiTiet(row)">
                    <td><img :src="row.anhGiay" alt="Ảnh" class="img-fluid rounded" style="width: 60px; height: 60px; object-fit: cover;" /></td>
                    <td>{{ row.tenSP }}</td>
                    <td>{{ row.maSPCT }}</td>
                    <td>{{ row.tenMauSac }}</td>
                    <td>{{ row.tenKichThuoc }}</td>
                    <td>{{ row.giaBan != null ? row.giaBan.toLocaleString() : '0' }} VND</td>
                    <td>{{ row.soLuongTonKho }}</td>
                  </tr>
                </tbody>
              </table>
            </div>

            <!-- Pagination -->
            <nav class="mt-3">
              <ul class="pagination justify-content-center">
                <li class="page-item" :class="{ disabled: listSanPhamChiTiet.number === 0 }">
                  <button class="page-link" @click="onProductDetailPageChange(listSanPhamChiTiet.number)">Trước</button>
                </li>
                <li class="page-item">
                  <span class="page-link">{{ listSanPhamChiTiet.number + 1 }} / {{ Math.ceil(listSanPhamChiTiet.totalElements / listSanPhamChiTiet.size) }}</span>
                </li>
                <li class="page-item" :class="{ disabled: listSanPhamChiTiet.number + 1 >= Math.ceil(listSanPhamChiTiet.totalElements / listSanPhamChiTiet.size) }">
                  <button class="page-link" @click="onProductDetailPageChange(listSanPhamChiTiet.number + 2)">Sau</button>
                </li>
                <li class="page-item disabled">
                  <span class="page-link">Tổng: {{ listSanPhamChiTiet.totalElements }}</span>
                </li>
              </ul>
            </nav>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" @click="productDetailModal = false">Đóng</button>
          </div>
        </div>
      </div>
    </div>

    <!-- Modal Hóa Đơn -->
    <div v-if="modalHoaDon" class="modal fade show d-block" tabindex="-1" style="background: rgba(0,0,0,0.6);">
      <div class="modal-dialog">
        <div class="modal-content">
          <div class="modal-header bg-primary text-white">
            <h5 class="modal-title">Hóa đơn bán hàng</h5>
            <button type="button" class="btn-close btn-close-white" @click="modalHoaDon = false"></button>
          </div>
          <div class="modal-body">
            <div v-if="hoaDonIn">
              <div class="text-center">
                <h3>NEXVIBE</h3>
                <div>SĐT: 0123456789</div>
                <div>Email: nexvibeweb@gmail.com</div>
                <div>Địa chỉ: FPT POLYTECHNIC Cơ Sở Trịnh Văn Bô, Nam Từ Liêm, Hà Nội</div>
              </div>
              <h4 class="text-center mt-3">HÓA ĐƠN BÁN HÀNG</h4>
              <div>Mã hóa đơn: {{ hoaDonIn.maHoaDon }}</div>
              <div>Ngày tạo: {{ formatDate(hoaDonIn.ngayTao) }}</div>
              <div>Khách hàng: {{ hoaDonIn.khachHang || 'Khách lẻ' }}</div>
              <div v-if="hoaDonIn.thanhToan">Phương thức thanh toán: {{ hoaDonIn.thanhToan.phuongThuc }}</div>
              <div v-if="hoaDonIn.thanhToan && hoaDonIn.thanhToan.maGiaoDich">Mã giao dịch: {{ hoaDonIn.thanhToan.maGiaoDich }}</div>
              <table class="table table-striped mt-3">
                <thead>
                  <tr>
                    <th>Tên sản phẩm</th>
                    <th>Số lượng</th>
                    <th>Đơn giá</th>
                    <th>Thành tiền</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-if="hoaDonIn.sanPhams && hoaDonIn.sanPhams.length" v-for="sp in hoaDonIn.sanPhams" :key="sp.id">
                    <td>{{ sp.tenGiay }}</td>
                    <td>{{ sp.soLuong }}</td>
                    <td>{{ sp.giaBan != null ? sp.giaBan.toLocaleString() : '0' }} VND</td>
                    <td>{{ sp.thanhTien != null ? sp.thanhTien.toLocaleString() : '0' }} VND</td>
                  </tr>
                </tbody>
              </table>
              <div class="mt-3">
                <div>Tổng tiền hàng: {{ tinhTienHang(hoaDonIn).toLocaleString() }} VND</div>
                <div><b>Tổng tiền cần thanh toán: {{ tinhTongTien(hoaDonIn).toLocaleString() }} VND</b></div>
                <div v-if="hoaDonIn.thanhToan && hoaDonIn.thanhToan.soTien > tinhTongTien(hoaDonIn)">
                  <b>Tiền thừa trả lại: {{ (hoaDonIn.thanhToan.soTien - tinhTongTien(hoaDonIn)).toLocaleString() }} VND</b>
                </div>
              </div>
            </div>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" @click="modalHoaDon = false">Đóng</button>
            <button type="button" class="btn btn-success" @click="taoHoaDonMoiNgay">Tạo hóa đơn mới</button>
            <button type="button" class="btn btn-primary" @click="inHoaDon">In hóa đơn</button>
          </div>
        </div>
      </div>
    </div>

    <!-- Modal Thanh Toán -->
    <div v-if="modalThanhToan" class="modal fade show d-block" tabindex="-1" style="background: rgba(0,0,0,0.6); z-index: 3000; pointer-events: auto;">
      <div class="modal-dialog" style="z-index: 3001; pointer-events: auto;">
        <div class="modal-content" style="position: relative; z-index: 3002; pointer-events: auto;">
          <div class="modal-header bg-warning text-white">
            <h5 class="modal-title">THANH TOÁN</h5>
            <button type="button" class="btn-close btn-close-white" @click="closeThanhToanModal"></button>
          </div>
          <div class="modal-body text-center">
            <div class="mb-3">
              <h6>Tổng tiền cần thanh toán</h6>
              <p class="fw-bold text-danger">{{ tinhTongTien(thanhToanHoaDon).toLocaleString() }} VND</p>
            </div>
            <div class="d-flex justify-content-center gap-2 mb-3">
              <button
                type="button"
                class="btn btn-outline-primary"
                :class="{ active: thanhToanPhuongThuc === 'Tiền mặt' }"
                @click="thanhToanPhuongThuc = 'Tiền mặt'"
              >
                <i class="bi bi-cash"></i> TIỀN MẶT
              </button>
            </div>
            <!-- Tiền mặt -->
            <div v-if="thanhToanPhuongThuc === 'Tiền mặt'" class="mt-4 mb-4">
              <div class="mb-3">
                <label class="form-label">Số tiền khách đưa</label>
                <input
                  type="number"
                  class="form-control text-center"
                  v-model.number="thanhToanTienKhachDua"
                  @input="validateTienKhachDua"
                />
              </div>
              <div v-if="thanhToanTienKhachDua > tinhTongTien(thanhToanHoaDon)" class="mb-3">
                <label class="form-label">Tiền trả lại</label>
                <p class="fw-bold text-success">
                  {{ (thanhToanTienKhachDua - tinhTongTien(thanhToanHoaDon)).toLocaleString('vi-VN') }} VND
                </p>
              </div>
            </div>
          </div>
          <div class="modal-footer" style="position: relative; z-index: 3003; pointer-events: auto;">
            <button type="button" class="btn btn-secondary" @click="closeThanhToanModal">
              Hủy
            </button>
            <button
              type="button"
              class="btn btn-success"
              :disabled="thanhToanPhuongThuc === 'Tiền mặt' && thanhToanTienKhachDua < tinhTongTien(thanhToanHoaDon)"
              @click="xacNhanThanhToan"
            >
              Xác nhận
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Modal Chọn Khách Hàng -->
    <div v-if="modalCustomer" class="modal fade show d-block" tabindex="-1" style="background: rgba(0,0,0,0.6);">
      <div class="modal-dialog modal-lg">
        <div class="modal-content">
          <div class="modal-header bg-info text-white">
            <h5 class="modal-title">Chọn khách hàng</h5>
            <button type="button" class="btn-close btn-close-white" @click="modalCustomer = false"></button>
          </div>
          <div class="modal-body">
            <div class="input-group mb-3">
              <input
                v-model="customerSearch"
                type="text"
                class="form-control"
                placeholder="Tìm kiếm theo số điện thoại hoặc họ tên..."
                @input="debounceSearchCustomers"
              />
              <button class="btn btn-outline-secondary" type="button" @click="searchCustomers">
                <i class="bi bi-search"></i>
              </button>
            </div>
            <div class="table-responsive" style="max-height: 400px;">
              <div v-if="loadingCustomers" class="text-center py-3">
                <i class="bi bi-hourglass-split fs-1 text-primary"></i>
                <p>Đang tải danh sách khách hàng...</p>
              </div>
              <div v-else-if="!filteredCustomers || filteredCustomers.length === 0" class="text-center py-3">
                <i class="bi bi-exclamation-triangle fs-1 text-warning"></i>
                <p>Không tìm thấy khách hàng</p>
              </div>
              <table v-else class="table table-striped table-hover">
                <thead>
                  <tr>
                    <th class="text-center">STT</th>
                    <th>Họ tên</th>
                    <th>Số điện thoại</th>
                    <th>Giới tính</th>
                    <th>Trạng thái</th>
                    <th class="text-center">Thao tác</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="(customer, index) in filteredCustomers" :key="customer.id">
                    <td class="text-center">{{ (currentPageCustomer - 1) * pageSizeCustomer + index + 1 }}</td>
                    <td>{{ customer.tenKH }}</td>
                    <td>{{ customer.sdt }}</td>
                    <td>{{ customer.gioiTinh ? 'Nam' : 'Nữ' }}</td>
                    <td>
                      <span v-if="customer.trangThai" class="badge bg-success">Hoạt động</span>
                      <span v-else class="badge bg-secondary">Ngừng hoạt động</span>
                    </td>
                    <td class="text-center">
                      <button
                        class="btn btn-primary btn-sm"
                        @click="selectCustomer(customer, selectedHoaDon)"
                      >
                        CHỌN
                      </button>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
            <div class="d-flex justify-content-between align-items-center mt-3" v-if="!loadingCustomers && totalCustomers > 0">
              <span> Trang {{ currentPageCustomer }} / {{ Math.ceil(totalCustomers / pageSizeCustomer) }}</span>
              <div>
                <button
                  class="btn btn-outline-secondary btn-sm me-2"
                  :disabled="currentPageCustomer <= 1"
                  @click="fetchCustomers(currentPageCustomer - 2)"
                >
                  Trước
                </button>
                <button
                  class="btn btn-outline-secondary btn-sm"
                  :disabled="currentPageCustomer >= Math.ceil(totalCustomers / pageSizeCustomer)"
                  @click="fetchCustomers(currentPageCustomer)"
                >
                  Sau
                </button>
              </div>
              <span>Tổng: <strong>{{ totalCustomers }}</strong> khách hàng</span>
            </div>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" @click="modalCustomer = false">Đóng</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios';
import { ElMessage } from 'element-plus';
import _ from 'lodash';
import { useAuthStore } from '@/stores/auth';
import { useRouter } from 'vue-router';


export default {
  name: 'BanHangTaiQuay',
  setup() {
    const auth = useAuthStore();
    const router = useRouter();
    return { auth, router };
  },
  data() {
    return {
      hoaDons: [],  // Khởi tạo mảng rỗng
      tabActive: '',
      productSearchModal: false,
      productSearchQuery: '',
      productLoading: false,
      listSanPham: { content: [], number: 0, size: 5, totalElements: 0 },  // Khởi tạo content rỗng
      hoaDonChon: null,
      productDetailModal: false,
      listSanPhamChiTiet: { content: [], number: 0, size: 5, totalElements: 0 },  // Khởi tạo content rỗng
      selectedSanPham: null,
      modalHoaDon: false,
      hoaDonIn: null,
      modalThanhToan: false,
      thanhToanHoaDon: null,
      thanhToanTongTien: 0,
      thanhToanPhuongThuc: 'CHUYỂN KHOẢN',
      thanhToanTienKhachDua: 0,
      thanhToanMaGiaoDich: '',
      thanhToanLichSu: [],  // Khởi tạo mảng rỗng
      phuongThucThanhToans: [],  // Khởi tạo mảng rỗng
      modalCustomer: false,
      customerSearch: '',
      selectedHoaDon: null,
      customers: [],  // Khởi tạo mảng rỗng
      loadingCustomers: false,
      currentPageCustomer: 1,
      pageSizeCustomer: 10,
      totalCustomers: 0,
      categories: [],  // Khởi tạo mảng rỗng
      brands: [],  // Khởi tạo mảng rỗng
      colors: [],  // Khởi tạo mảng rỗng
      materials: [],  // Khởi tạo mảng rỗng
      selectedCategory: '',
      selectedBrand: '',
      selectedColor: '',
      selectedMaterial: '',
      pageSanPham: 1,
      pageSizeSanPham: 5,
      pageSanPhamChiTiet: 1,
      pageSizeSanPhamChiTiet: 5,
      //thay đổi số lượng
      isActionDisabled: false,
      debouncedTangSoLuong: null,
      debouncedGiamSoLuong: null,
    };
  },
  created() {
    this.checkAuth();
    this.fetchCategories();
    this.fetchBrands();
    this.fetchColors();
    this.fetchMaterials();
    this.fetchPhuongThucThanhToan();
    this.fetchPendingInvoices();

    this.debouncedTangSoLuong = _.debounce(this.tangSoLuong, 300);
    this.debouncedGiamSoLuong = _.debounce(this.giamSoLuong, 300);
  },
  beforeUnmount() {
    
  },
  computed: {
    tongTienDaThanhToan() {
      return this.thanhToanLichSu.reduce((sum, t) => sum + (Number(t.soTien) || 0), 0);
    },
    filteredCustomers() {
      return this.customers;
    },
  },
  methods: {
    async checkAuth() {
  try {
    console.log('checkAuth: Kiểm tra trạng thái đăng nhập');
    await this.auth.checkAuth();
    console.log('auth.user:', JSON.stringify(this.auth.user, null, 2));
    if (!this.auth.isAuthenticated) {
      ElMessage.error('Vui lòng đăng nhập với tài khoản admin!');
      this.router.push('/login');
      return false;
    }
    if (!this.auth.isAdmin()) {
      ElMessage.error('Yêu cầu quyền admin!');
      this.router.push('/login');
      return false;
    }
    if (!this.auth.user?.idNV || isNaN(this.auth.user.idNV)) {
      console.error('checkAuth: ID nhân viên không hợp lệ:', this.auth.user?.idNV);
      ElMessage.error('Không thể xác định ID nhân viên. Vui lòng đăng nhập lại!');
      this.router.push('/login');
      return false;
    }
    return true;
  } catch (error) {
    console.error('checkAuth: Lỗi kiểm tra đăng nhập -', error.response?.data || error.message);
    ElMessage.error('Lỗi kiểm tra đăng nhập, vui lòng đăng nhập lại!');
    this.router.push('/login');
    return false;
  }
},
async xacNhanThanhToan() {
      try {
        // Kiểm tra danh sách phương thức thanh toán
        console.log('Danh sách phương thức thanh toán:', JSON.stringify(this.phuongThucThanhToans, null, 2));
        if (!this.phuongThucThanhToans || this.phuongThucThanhToans.length === 0) {
          throw new Error('Danh sách phương thức thanh toán rỗng! Vui lòng kiểm tra API /phuongthucthanhtoan.');
        }

        // Kiểm tra số lượng tồn kho trước khi xác nhận thanh toán
        for (const sp of this.thanhToanHoaDon.sanPhams) {
          const response = await axios.get(`http://localhost:8080/admin/api/sanphamchitiet/${sp.id}`, {
            withCredentials: true,
          });
          const sanPhamChiTiet = response.data;
          console.log(`Kiểm tra tồn kho sản phẩm ${sp.tenGiay}: Còn lại ${sanPhamChiTiet.soLuong}, cần ${sp.soLuong}`);
          if (sanPhamChiTiet.soLuong < sp.soLuong) {
            throw new Error(`Số lượng tồn kho không đủ cho sản phẩm ${sp.tenGiay}! Còn lại: ${sanPhamChiTiet.soLuong}`);
          }
        }

        // Chuẩn bị chi tiết sản phẩm
        const sanPhamChiTietPromises = this.thanhToanHoaDon.sanPhams.map(sp =>
          axios.get(`http://localhost:8080/admin/api/sanphamchitiet/${sp.id}`, {
            withCredentials: true,
          }).then(response => ({
            sp,
            sanPhamChiTiet: response.data,
          }))
        );
        const sanPhamChiTietResults = await Promise.all(sanPhamChiTietPromises);

        this.thanhToanHoaDon.chiTietSanPham = sanPhamChiTietResults.map(({ sp, sanPhamChiTiet }) => ({
          idHDCT: sp.idHDCT || null,
          idCtSanPham: sp.id,
          idSP: sp.idSP,
          maSPCT: sp.maCtSanPham,
          tenSanPham: sp.tenGiay,
          donGia: Number(sp.giaBan.toFixed(2)),
          soLuong: Number(sp.soLuong),
          thanhTien: Number((sp.giaBan * sp.soLuong).toFixed(2)),
          tenSize: sp.tenKichThuoc,
          tenMauSac: sp.tenMauSac,
          tenThuongHieu: sp.tenTH,
          tenChatLieu: sp.tenChatLieu,
          anhGiay: sp.anhGiay,
          soLuongTonKho: Number(sanPhamChiTiet.soLuong),
          ngayTao: sp.ngayTao || new Date().toISOString(),
        }));

        const thanhToanInfo = {
          phuongThuc: this.thanhToanPhuongThuc,
          soTien: this.thanhToanPhuongThuc === 'Tiền mặt' ? this.thanhToanTienKhachDua : this.thanhToanTongTien,
          maGiaoDich: this.thanhToanMaGiaoDich || null,
          ngayThanhToan: new Date().toISOString(),
          idPT: 2, // Explicitly set idPT to 2 for CHUYỂN KHOẢN
        };
        console.log('Thông tin thanh toán:', JSON.stringify(thanhToanInfo, null, 2));

        // Update invoice with payment info and status
        this.thanhToanHoaDon.thanhToan = thanhToanInfo;
        this.thanhToanHoaDon.trangThai = 'HOAN_THANH';
        this.thanhToanHoaDon.maGiaoDich = thanhToanInfo.maGiaoDich;
        this.thanhToanHoaDon.idPT = 2; // Set idPT for invoice

        // Call API to update invoice
        await this.capNhatHoaDon(this.thanhToanHoaDon, 'Hoàn thành');

        // Update UI
        this.thanhToanLichSu.push(thanhToanInfo);
        this.modalThanhToan = false;
        this.hoaDonIn = { ...this.thanhToanHoaDon };
        this.modalHoaDon = true;
        this.hoaDons = this.hoaDons.filter(hd => hd.maHoaDon !== this.thanhToanHoaDon.maHoaDon);
        this.tabActive = this.hoaDons.length > 0 ? this.hoaDons[0].maHoaDon : '';
        if (this.hoaDonChon && this.hoaDonChon.maHoaDon === this.thanhToanHoaDon.maHoaDon) {
          this.hoaDonChon = null;
        }
        ElMessage.success('Thanh toán thành công!');
      } catch (error) {
        console.error('xacNhanThanhToan:', error);
        ElMessage.error('Không thể xác nhận thanh toán: ' + (error.response?.data?.message || error.message));
      }
    },
    async checkAndToggleShipping(hd){
      if (!hd || !hd.sanPhams) return;
      const totalQuantity = hd.sanPhams.reduce((sum, sp) => sum + Number(sp.soLuong), 0)
      if (totalQuantity >= 20 && !hd.isShipping){
        if(!hd.idKhachHang){
          ElMessage.error('Vui lòng chọn khách hàng trước khi bật giao hàng!');
          return;
        }
        hd.isShipping = true;
        try {
          await this.capNhatHoaDon(hd, hd.trangThai || 'Chờ thanh toán');
          ElMessage.success('Đã tự động bật giao hàng do số lượng lớn');
        } catch (error) {
          console.error('Lỗi khi cập nhật trạng thái giao hàng:', error);
          ElMessage.error('Không thể cập nhật trạng thái giao hàng!');
          hd.isShipping = false; // Reset nếu có lỗi
        }
      }
      else if (totalQuantity < 20 && hd.isShipping){
        hd.isShipping = false;
        try {
          await this.capNhatHoaDon(hd, hd.trangThai || 'Chờ thanh toán');
          ElMessage.info('Đã tự động tắt giao hàng do số lượng nhỏ');
        } catch (error) {
          console.error('Lỗi khi cập nhật trạng thái giao hàng:', error);
          ElMessage.error('Không thể cập nhật trạng thái giao hàng!');
          hd.isShipping = true; // Reset nếu có lỗi
        }
      }
    },
    async handleShippingToggle(hd) {
      if (hd.isShipping && !hd.idKhachHang) {
        ElMessage.error('Vui lòng chọn khách hàng trước khi bật giao hàng!');
        hd.isShipping = false; // Reset trạng thái giao hàng
        return;
      }
      try {
        await this.capNhatHoaDon(hd, hd.trangThai || 'Chờ thanh toán');
        ElMessage.success(hd.isShipping ? 'Đã bật giao hàng' : 'Đã tắt giao hàng');
      } catch (error) {
        console.error('Lỗi khi cập nhật trạng thái giao hàng:', error);
        ElMessage.error('Không thể cập nhật trạng thái giao hàng!');
        hd.isShipping = false; // Reset nếu có lỗi
      }
    },
    async fetchPendingInvoices() {
      try {
        const response = await axios.get('http://localhost:8080/admin/api/hoadon', {
          params: {
            trangThai: 'Chờ thanh toán,DA_THANH_TOAN'
          },
          withCredentials: true,
          paramsSerializer: params => {
            return Object.entries(params)
              .filter(([_, value]) => value != null)
              .map(([key, value]) => `${key}=${encodeURIComponent(value)}`)
              .join('&');
          },
        });
        console.log('Raw API response:', JSON.stringify(response.data, null, 2));
        const content = response.data.content || []; // Đảm bảo content là mảng rỗng nếu undefined
        this.hoaDons = content
          .filter(hd => {
            if (!hd.idHD || isNaN(hd.idHD)) {
              console.warn(`Hóa đơn không hợp lệ, thiếu idHD:`, hd);
              return false;
            }
            return ['Chờ thanh toán', 'DA_THANH_TOAN'].includes(hd.trangThai);
          })
          .map(hd => {
            const chiTietSanPham = hd.chiTietSanPham || [];
            const sanPhams = chiTietSanPham.map(async ct => {
              if (!ct.idCtSanPham || !ct.maSPCT || !ct.tenSanPham) {
                console.warn(`Dữ liệu chi tiết sản phẩm không hợp lệ cho hóa đơn ${hd.maHD}:`, ct);
                return null;
              }
              return {
                id: ct.idCtSanPham,
                idSP: ct.idSP,
                idHDCT: ct.idHDCT || null,
                maCtSanPham: ct.maSPCT,
                tenGiay: ct.tenSanPham,
                giaBan: parseFloat(ct.donGia) || 0,
                soLuong: Number(ct.soLuong) || 1,
                soLuongTonKho: Number(ct.soLuongTonKho) || 0,
                thanhTien: parseFloat(ct.thanhTien) || (parseFloat(ct.donGia) * Number(ct.soLuong)),
                tenKichThuoc: ct.tenSize || 'N/A',
                tenMauSac: ct.tenMauSac || 'N/A',
                tenThuongHieu: ct.tenTH || 'N/A',
                tenChatLieu: ct.tenCL || 'N/A',
                anhGiay: ct.anhGiay || 'https://placehold.co/60x60',
              };
            });
            return Promise.all(sanPhams).then(resolvedSanPhams => {
              const thanhToan = hd.thanhToan
                ? {
                    phuongThuc: hd.thanhToan.phuongThuc || 'N/A',
                    soTien: parseFloat(hd.thanhToan.soTien) || 0,
                    maGiaoDich: hd.thanhToan.maGiaoDich || '',
                    idPT: hd.thanhToan.idPT || null,
                  }
                : null;
              console.log(`Hóa đơn ${hd.maHD} thanhToan:`, thanhToan);
              return {
                idHD: hd.idHD,
                maHoaDon: hd.maHD,
                sanPhams: resolvedSanPhams.filter(sp => sp !== null),
                ngayTao: hd.ngayTao,
                ngaySua: hd.ngaySua,
                tongTien: parseFloat(hd.tongTien) || 0,
                trangThai: hd.trangThai,
                loaiHoaDon: hd.loaiHoaDon,
                totalProducts: hd.totalProducts || resolvedSanPhams.filter(sp => sp !== null).length,
                idKhachHang: hd.idKhachHang,
                khachHang: hd.customerName || 'Khách lẻ',
                idNhanVien: hd.idNhanVien,
                idPT: hd.idPT,
                maGiaoDich: hd.maGiaoDich,
                thanhToan,
              };
            });
          });
        // Chờ tất cả các hóa đơn được ánh xạ
        this.hoaDons = await Promise.all(this.hoaDons);
        console.log('Danh sách hóa đơn sau ánh xạ:', JSON.stringify(this.hoaDons, null, 2));
        if (this.hoaDons.length === 0) {
          ElMessage.warning('Không tìm thấy hóa đơn đang chờ hoặc đã thanh toán.');
        } else if (this.hoaDons.length > 0 && !this.tabActive) {
          this.tabActive = this.hoaDons[0].maHoaDon;
        }
      } catch (error) {
        console.error('Lỗi khi tải hóa đơn:', error.response?.data || error.message);
        ElMessage.error('Không thể tải danh sách hóa đơn!');
        this.hoaDons = []; // Đảm bảo mảng rỗng nếu lỗi
      }
    },
    async taoHoaDon() {
  try {
    const isAuthenticated = await this.checkAuth();
    if (!isAuthenticated) {
      return;
    }
    console.log('taoHoaDon: Auth state:', {
      isAuthenticated: this.auth.isAuthenticated,
      user: JSON.stringify(this.auth.user, null, 2),
      isAdmin: this.auth.isAdmin(),
    });

    const hoaDonDTO = {
      idNhanVien: Number(this.auth.user.idNV),
      trangThai: 'Chờ thanh toán',
      loaiHoaDon: 'Tại quầy',
      tongTien: 0,
      chiTietSanPham: [],
      idKhachHang: null,
      idPT: null,
      maGiaoDich: null,
      ngayTao: new Date().toISOString(),
      ngaySua: new Date().toISOString(),
    };

    console.log('taoHoaDon: Sending hoaDonDTO=', JSON.stringify(hoaDonDTO, null, 2));

    const response = await axios.post('http://localhost:8080/admin/api/hoadon', hoaDonDTO, {
      withCredentials: true,
      headers: { 'Content-Type': 'application/json; charset=UTF-8' },
    });

    console.log('taoHoaDon: Response=', JSON.stringify(response.data, null, 2));
    this.hoaDons.push({
      idHD: response.data.idHD,
      maHoaDon: response.data.maHD,
      sanPhams: [],
      ngayTao: response.data.ngayTao,
      ngaySua: response.data.ngaySua,
      tongTien: response.data.tongTien || 0,
      trangThai: response.data.trangThai,
      loaiHoaDon: response.data.loaiHoaDon,
      totalProducts: 0,
      idKhachHang: response.data.idKhachHang,
      khachHang: response.data.customerName || 'Khách lẻ',
      idNhanVien: response.data.idNhanVien,
      idPT: response.data.idPT,
      maGiaoDich: response.data.maGiaoDich,
      thanhToan: null,
    });
    this.tabActive = response.data.maHD;
    ElMessage.success('Tạo hóa đơn thành công!');
  } catch (error) {
    console.error('taoHoaDon: Error:', {
      message: error.message,
      response: error.response ? {
        status: error.response.status,
        data: error.response.data
      } : null
    });
    let errorMessage = 'Không thể tạo hóa đơn!';
    if (error.response) {
      if (error.response.status === 400) {
        errorMessage = error.response.data.message || 'Dữ liệu không hợp lệ!';
      } else if (error.response.status === 401 || error.response.status === 403) {
        errorMessage = 'Phiên đăng nhập hết hạn hoặc không có quyền!';
        this.router.push('/login');
      } else if (error.response.data?.message) {
        errorMessage = error.response.data.message;
      }
    }
    ElMessage.error(errorMessage);
  }
},
    async fetchSanPhamList() {
      this.productLoading = true;
      try {
        await this.checkAuth();
        const params = {
          page: this.pageSanPham - 1,
          size: this.pageSizeSanPham,
          tenSP: this.productSearchQuery || '',
          danhMuc: this.selectedCategory ? [this.selectedCategory] : null,
          thuongHieu: this.selectedBrand ? [this.selectedBrand] : null,
          chatLieu: this.selectedMaterial ? [this.selectedMaterial] : null,
        };
        console.log('Tham số gửi API:', JSON.stringify(params, null, 2));
        const response = await axios.get('http://localhost:8080/admin/api/san-pham', {
          params,
          withCredentials: true,
          paramsSerializer: params => {
            return Object.entries(params)
              .filter(([_, value]) => value != null)
              .map(([key, value]) => {
                if (Array.isArray(value)) {
                  return value.map(v => `${key}=${encodeURIComponent(v)}`).join('&');
                }
                return `${key}=${encodeURIComponent(value)}`;
              })
              .join('&');
          },
        });
        console.log('Dữ liệu API sản phẩm:', JSON.stringify(response.data, null, 2));
        this.listSanPham = {
          content: response.data.content ? response.data.content.map(item => ({
            id: item.idSP || null,
            maSPCT: item.maSP || 'N/A',
            maCtSanPham: item.maSP || 'N/A',
            tenSP: item.tenSP || 'Không xác định',
            tenGiay: item.tenSP || 'Không xác định',
            giaBan: item.gia != null ? Number(item.gia) : 0,
            soLuongTonKho: Number(item.tongSoLuongSanPham) || 0,
            moTa: item.moTa || '',
            trangThai: item.trangThai != null ? item.trangThai : true,
            tenDanhMuc: item.idDanhMuc ? this.categories.find(cat => cat.value === item.idDanhMuc)?.label || 'N/A' : 'N/A',
            tenThuongHieu: item.idThuongHieu ? this.brands.find(brand => brand.value === item.idThuongHieu)?.label || 'N/A' : 'N/A',
            tenChatLieu: item.idChatLieu ? this.materials.find(mat => mat.value === item.idChatLieu)?.label || 'N/A' : 'N/A',
            anhGiay: item.imageLink || 'https://placehold.co/60x60',
          })) : [],  // Đảm bảo content rỗng nếu undefined
          number: response.data.number || 0,
          size: response.data.size || 5,
          totalElements: response.data.totalElements || 0,
        };
        if (this.listSanPham.totalElements === 0) {
          ElMessage.warning('Không tìm thấy sản phẩm nào phù hợp.');
        }
      } catch (error) {
        console.error('Lỗi khi lấy danh sách sản phẩm:', error.response?.data || error.message);
        this.listSanPham = { content: [], number: 0, size: 5, totalElements: 0 };  // Gán mặc định nếu lỗi
        ElMessage.error(`Không thể tải danh sách sản phẩm: ${error.response?.data?.message || error.message}`);
      } finally {
        this.productLoading = false;
      }
    },
    async fetchSanPhamChiTietList(idSP) {
      this.productLoading = true;
      try {
        await this.checkAuth();
        const response = await axios.get(`http://localhost:8080/admin/api/sanphamchitiet/bySanPham/${idSP}`, {
          withCredentials: true,
        });
        console.log('Dữ liệu API sản phẩm chi tiết:', JSON.stringify(response.data, null, 2));
        const dataContent = Array.isArray(response.data) ? response.data : [];
        this.listSanPhamChiTiet = {
          content: dataContent.map(item => {
            if (!item.id || !item.maSPCT) {
              console.warn('Sản phẩm chi tiết không hợp lệ:', item);
              return null;
            }
            return {
              id: item.id || null,
              idSP: item.idSP || idSP,
              maSPCT: item.maSPCT || 'N/A',
              maCtSanPham: item.maSPCT || 'N/A',
              tenSP: item.tenSP || 'Không xác định',
              tenGiay: item.tenSP || 'Không xác định',
              giaBan: item.gia != null ? Number(item.gia) : 0,
              soLuongTonKho: Number(item.soLuong) || 0,
              tenMauSac: item.tenMauSac || 'N/A',
              tenKichThuoc: item.tenSize || 'N/A',
              anhGiay: item.linkAnhDauTien || (item.imageLinks && item.imageLinks.length > 0 ? item.imageLinks[0] : 'https://placehold.co/60x60'),
              moTa: item.moTa || '',
              trangThai: item.trangThai != null ? item.trangThai : true,
            };
          }).filter(item => item !== null),
          number: 0,
          size: dataContent.length,
          totalElements: dataContent.length,
        };
        if (this.listSanPhamChiTiet.totalElements === 0) {
          ElMessage.warning('Không tìm thấy sản phẩm chi tiết nào cho sản phẩm này.');
        }
      } catch (error) {
        console.error('Lỗi khi lấy danh sách sản phẩm chi tiết:', error.response?.data || error.message);
        this.listSanPhamChiTiet = { content: [], number: 0, size: 5, totalElements: 0 };  // Gán mặc định nếu lỗi
        ElMessage.error(`Không thể tải danh sách sản phẩm chi tiết: ${error.response?.data?.message || error.message}`);
      } finally {
        this.productLoading = false;
      }
    },
    async showChonSanPham(hd, isQR = false) {
      this.hoaDonChon = hd;
      this.productSearchModal = true;
      this.productSearchQuery = '';
      this.selectedCategory = '';
      this.selectedBrand = '';
      this.selectedColor = '';
      this.selectedMaterial = '';
      this.pageSanPham = 1;
      await this.fetchSanPhamList();
      if (isQR) {
        ElMessage.info('Chức năng quét QR chưa được triển khai');
      }
    },
    async chonSanPham(sp) {
      this.selectedSanPham = sp;
      this.productSearchModal = false;
      this.productDetailModal = true;
      this.pageSanPhamChiTiet = 1;
      await this.fetchSanPhamChiTietList(sp.id);
    },
    async themSanPhamVaoHoaDon(hd, sp) {
      try {
        await this.checkAuth();
        const response = await axios.get(`http://localhost:8080/api/sanphamchitiet/${sp.idCtSanPham}`, {
          withCredentials: true,
        });
        const sanPhamChiTiet = response.data;
        if (sanPhamChiTiet.soLuong <= 0) {
          ElMessage.error(`Sản phẩm ${sp.tenSanPham} đã hết hàng!`);
          return;
        }
        if (sanPhamChiTiet.soLuong < sp.soLuong) {
          ElMessage.error(`Số lượng tồn kho không đủ cho sản phẩm ${sp.tenSanPham}! Còn lại: ${sanPhamChiTiet.soLuong}`);
          return;
        }

        const sanPham = {
          idCtSanPham: sp.idCtSanPham,
          tenSanPham: sp.tenSanPham,
          soLuong: sp.soLuong || 1,
          donGia: sp.donGia,
          thanhTien: (sp.donGia || 0) * (sp.soLuong || 1),
        };
        if (!hd.sanPhams) hd.sanPhams = [];  // Khởi tạo nếu undefined
        const index = hd.sanPhams.findIndex(item => item.idCtSanPham === sp.idCtSanPham);
        if (index !== -1) {
          hd.sanPhams[index].soLuong += sp.soLuong || 1;
          hd.sanPhams[index].thanhTien = hd.sanPhams[index].soLuong * hd.sanPhams[index].donGia;
        } else {
          hd.sanPhams.push(sanPham);
        }
        await this.capNhatHoaDonChiTiet(sanPham, hd);
        this.tinhTongTien(hd);
        ElMessage.success(`Đã thêm sản phẩm ${sp.tenSanPham} vào hóa đơn ${hd.maHoaDon}`);
      } catch (error) {
        console.error('themSanPhamVaoHoaDon:', error.response?.data || error.message);
        ElMessage.error('Không thể thêm sản phẩm: ' + (error.response?.data?.error || error.message));
      }
    },
    async capNhatHoaDon(hd, trangThai) {
      try {
        const calculatedTongTien = this.tinhTongTien(hd);
        const hoaDonDTO = {
          idHD: hd.idHD,
          maHD: hd.maHoaDon,
          idKhachHang: hd.idKhachHang || null,
          customerName: hd.khachHang || 'Khách lẻ',
          idNhanVien: hd.idNhanVien,
          ngayTao: hd.ngayTao,
          ngaySua: new Date().toISOString(),
          tongTien: Number(calculatedTongTien.toFixed(2)),
          trangThai: trangThai || 'Chờ thanh toán', // Gán mặc định
          loaiHoaDon: hd.loaiHoaDon || 'Tại quầy',
          totalProducts: hd.sanPhams ? hd.sanPhams.reduce((sum, sp) => sum + sp.soLuong, 0) : 0,
          idPT: hd.idPT || null,
          maGiaoDich: hd.maGiaoDich || null,
          chiTietSanPham: hd.sanPhams ? hd.sanPhams.map(sp => ({
            idHDCT: sp.idHDCT || null,
            idCtSanPham: Number(sp.id),
            idSP: Number(sp.idSP),
            maSPCT: sp.maCtSanPham,
            tenSanPham: sp.tenGiay,
            donGia: Number(sp.giaBan.toFixed(2)),
            soLuong: Number(sp.soLuong),
            thanhTien: Number((sp.giaBan * sp.soLuong).toFixed(2)),
            tenSize: sp.tenKichThuoc,
            tenMauSac: sp.tenMauSac,
            tenThuongHieu: sp.tenTH,
            tenChatLieu: sp.tenChatLieu,
            anhGiay: sp.anhGiay,
            soLuongTonKho: Number(sp.soLuongTonKho),
            ngayTao: sp.ngayTao || new Date().toISOString(),
            trangThai: true,
          })) : [],
        };
        console.log('Gửi hoaDonDTO đến backend:', JSON.stringify(hoaDonDTO, null, 2));
        const response = await axios.put(`http://localhost:8080/admin/api/hoadon/${hd.idHD}`, hoaDonDTO, {
          withCredentials: true,
          headers: { 'Content-Type': 'application/json; charset=UTF-8' },
        });
        console.log('Phản hồi từ PUT /hoadon:', JSON.stringify(response.data, null, 2));
        hd.tongTien = Number(response.data.tongTien) || calculatedTongTien;
        hd.trangThai = response.data.trangThai || trangThai || 'Chờ thanh toán';
        return response.data; // Trả về dữ liệu phản hồi
      } catch (error) {
        console.error('Lỗi khi cập nhật hóa đơn:', error.response?.data || error.message);
        ElMessage.error(`Không thể cập nhật hóa đơn: ${error.response?.data?.message || error.message}`);
        throw error;
      }
    },
    async chonSanPhamChiTiet(sanPhamChiTiet) {
  try {
    console.log(`[DEBUG] chonSanPhamChiTiet called with id: ${sanPhamChiTiet.id}`);
    if (!this.hoaDonChon || !this.hoaDonChon.idHD || isNaN(this.hoaDonChon.idHD)) {
      ElMessage.error('Vui lòng chọn hoặc tạo một hóa đơn trước khi thêm sản phẩm!');
      return;
    }

    // Lấy thông tin sản phẩm chi tiết từ server
    const response = await axios.get(`http://localhost:8080/admin/api/sanphamchitiet/${sanPhamChiTiet.id}`, {
      withCredentials: true,
    });
    const sanPhamChiTietData = response.data;

    const existingProduct = this.hoaDonChon.sanPhams.find(sp => sp.id === sanPhamChiTiet.id);
    if (existingProduct) {
      const newSoLuong = Number(existingProduct.soLuong) + 1;
      if (newSoLuong > sanPhamChiTietData.soLuong) {
        ElMessage.error(`Số lượng tồn kho không đủ cho sản phẩm ${sanPhamChiTiet.tenGiay}! Còn lại: ${sanPhamChiTietData.soLuong}`);
        return;
      }

      existingProduct.soLuong = newSoLuong;
      existingProduct.thanhTien = existingProduct.giaBan * newSoLuong;
      existingProduct.soLuongTonKho = sanPhamChiTietData.soLuong - newSoLuong; // Chỉ cập nhật cục bộ
      await this.capNhatHoaDonChiTiet(existingProduct, this.hoaDonChon);
      ElMessage.success(`Đã cập nhật số lượng sản phẩm ${sanPhamChiTiet.tenGiay} trong hóa đơn`);
    } else {
      if (sanPhamChiTietData.soLuong <= 0) {
        ElMessage.error(`Sản phẩm ${sanPhamChiTiet.tenGiay} đã hết hàng!`);
        return;
      }

      const newProduct = {
        id: sanPhamChiTiet.id,
        idSP: sanPhamChiTiet.idSP,
        idHDCT: null,
        maCtSanPham: sanPhamChiTiet.maSPCT || sanPhamChiTiet.maCtSanPham || 'N/A',
        tenGiay: sanPhamChiTiet.tenGiay,
        giaBan: parseFloat(sanPhamChiTiet.giaBan) || 0,
        soLuong: 1,
        soLuongTonKho: sanPhamChiTietData.soLuong - 1, // Chỉ cập nhật cục bộ
        thanhTien: parseFloat(sanPhamChiTiet.giaBan) || 0,
        tenKichThuoc: sanPhamChiTiet.tenKichThuoc || 'N/A',
        tenMauSac: sanPhamChiTiet.tenMauSac || 'N/A',
        tenThuongHieu: sanPhamChiTiet.tenThuongHieu || 'N/A',
        tenChatLieu: sanPhamChiTiet.tenChatLieu || 'N/A',
        anhGiay: sanPhamChiTiet.anhGiay || 'https://placehold.co/60x60',
      };
      await this.themHoaDonChiTiet(newProduct, this.hoaDonChon);
      ElMessage.success('Thêm sản phẩm vào hóa đơn thành công!');
    }

    this.productDetailModal = false;
    this.$forceUpdate();
  } catch (error) {
    console.error('Lỗi khi thêm/cập nhật sản phẩm:', error);
    ElMessage.error(error.message || 'Không thể thêm/cập nhật sản phẩm vào hóa đơn!');
  }
},
    async themHoaDonChiTiet(newProduct, hd) {
  try {
    // Kiểm tra dữ liệu đầu vào
    if (!hd || !hd.idHD || isNaN(hd.idHD)) {
      throw new Error('ID hóa đơn không hợp lệ');
    }
    if (!newProduct.id || !newProduct.maCtSanPham || isNaN(newProduct.giaBan)) {
      throw new Error('Dữ liệu sản phẩm không hợp lệ');
    }

    const chiTietDTO = {
      idHDCT: newProduct.idHDCT || null,
      idHD: Number(hd.idHD),
      idCtSanPham: Number(newProduct.id),
      idSP: Number(newProduct.idSP),
      maSPCT: newProduct.maCtSanPham,
      tenSanPham: newProduct.tenGiay,
      donGia: Number(newProduct.giaBan.toFixed(2)),
      soLuong: Number(newProduct.soLuong) || 1,
      thanhTien: Number((newProduct.giaBan * (newProduct.soLuong || 1)).toFixed(2)),
      tenSize: newProduct.tenKichThuoc || 'N/A',
      tenMauSac: newProduct.tenMauSac || 'N/A',
      tenThuongHieu: newProduct.tenThuongHieu || 'N/A',
      tenChatLieu: newProduct.tenChatLieu || 'N/A',
      anhGiay: newProduct.anhGiay,
      soLuongTonKho: Number(newProduct.soLuongTonKho),
      ngayTao: newProduct.ngayTao || new Date().toISOString(),
      ngaySua: new Date().toISOString(),
      trangThai: true,
    };

    let response;
    if (newProduct.idHDCT) {
      // Nếu đã có chi tiết hóa đơn thì cập nhật
      response = await axios.put(`http://localhost:8080/admin/api/hoadonchitiet/${newProduct.idHDCT}`, chiTietDTO, {
        withCredentials: true,
        headers: { 'Content-Type': 'application/json; charset=UTF-8' },
      });
      const index = hd.sanPhams.findIndex(sp => sp.id === newProduct.id);
      if (index !== -1) {
        hd.sanPhams[index] = {
          ...hd.sanPhams[index],
          soLuong: chiTietDTO.soLuong,
          thanhTien: chiTietDTO.thanhTien,
        };
      }
    } else {
      // Nếu chưa có thì tạo mới
      response = await axios.post('http://localhost:8080/admin/api/hoadonchitiet', chiTietDTO, {
        withCredentials: true,
        headers: { 'Content-Type': 'application/json; charset=UTF-8' },
      });
      hd.sanPhams.push({
        ...newProduct,
        idHDCT: response.data.idHDCT,
        soLuong: chiTietDTO.soLuong,
        thanhTien: chiTietDTO.thanhTien,
      });
    }

    hd.sanPhams = [...hd.sanPhams]; // Đảm bảo reactive
    await this.capNhatHoaDon(hd, hd.trangThai || 'Chờ thanh toán');
  } catch (error) {
    console.error('Lỗi khi thêm/cập nhật chi tiết hóa đơn:', error);
    throw new Error(error.response?.data?.message || error.message);
  }
},

    async refreshSanPhamTonKho(sanPhamId, hd) {
      try {
        const response = await axios.get(`http://localhost:8080/admin/api/sanphamchitiet/${sanPhamId}`, {
          withCredentials: true,
        });
        const sanPhamChiTietData = response.data;
        const index = hd.sanPhams.findIndex(sp => sp.id === sanPhamId);
        if (index !== -1) {
          Vue.set(hd.sanPhams, index, {
            ...hd.sanPhams[index],
            soLuongTonKho: sanPhamChiTietData.soLuong,
          });
        }
        console.log(`[DEBUG] Làm mới tồn kho: ${sanPhamChiTietData.soLuong}, ID: ${sanPhamId}`);
      } catch (error) {
        console.error('Lỗi khi làm mới tồn kho:', error);
      }
    },
    async capNhatHoaDonChiTiet(sp, hd) {
  try {
    // Kiểm tra dữ liệu đầu vào
    if (!hd || !hd.idHD || isNaN(hd.idHD)) {
      throw new Error('ID hóa đơn không hợp lệ');
    }
    if (!sp.id || isNaN(sp.giaBan) || isNaN(sp.soLuong)) {
      throw new Error('Dữ liệu sản phẩm không hợp lệ');
    }

    let thanhTien = Number(sp.giaBan) * Number(sp.soLuong);

    const chiTietDTO = {
      idHDCT: sp.idHDCT || null,
      idHD: Number(hd.idHD),
      idCtSanPham: Number(sp.id),
      idSP: Number(sp.idSP),
      maSPCT: sp.maCtSanPham,
      tenSanPham: sp.tenGiay,
      donGia: Number(sp.giaBan.toFixed(2)),
      soLuong: Number(sp.soLuong),
      thanhTien: Number(thanhTien.toFixed(2)),
      tenSize: sp.tenKichThuoc,
      tenMauSac: sp.tenMauSac,
      tenThuongHieu: sp.tenTH,
      tenChatLieu: sp.tenChatLieu,
      anhGiay: sp.anhGiay,
      soLuongTonKho: Number(sp.soLuongTonKho),
      ngayTao: sp.ngayTao ? new Date(sp.ngayTao).toISOString() : new Date().toISOString(),
      ngaySua: new Date().toISOString(),
      trangThai: true,
    };

    console.log('Cập nhật chi tiết hóa đơn:', JSON.stringify(chiTietDTO, null, 2));

    // Gửi request PUT để cập nhật chi tiết hóa đơn
    const response = await axios.put(
      `http://localhost:8080/admin/api/hoadonchitiet/${sp.idHDCT || ''}`,
      chiTietDTO,
      {
        withCredentials: true,
        headers: { 'Content-Type': 'application/json; charset=UTF-8' },
      }
    );
    console.log('Phản hồi từ PUT /hoadonchitiet:', JSON.stringify(response.data, null, 2));

    // Cập nhật dữ liệu sản phẩm cục bộ
    sp.thanhTien = chiTietDTO.thanhTien;

    // Cập nhật tổng tiền hóa đơn cục bộ
    hd.tongTien = hd.sanPhams.reduce((total, item) => total + Number(item.thanhTien), 0);

    // Cập nhật hóa đơn trên server
    const hoaDonDTO = {
      idHD: Number(hd.idHD),
      maHD: hd.maHD,
      idKhachHang: hd.idKhachHang || null,
      idNhanVien: hd.idNhanVien || null,
      idPT: hd.idPT || null,
      ngayTao: hd.ngayTao ? new Date(hd.ngayTao).toISOString() : new Date().toISOString(),
      ngaySua: new Date().toISOString(),
      tongTien: Number(hd.tongTien.toFixed(2)),
      loaiHoaDon: hd.loaiHoaDon || 'BÁN HÀNG',
      trangThai: hd.trangThai || 'Chờ thanh toán',
      chiTietSanPham: hd.sanPhams.map(item => ({
        idHDCT: item.idHDCT,
        idCtSanPham: Number(item.id),
        idSP: Number(item.idSP),
        maSPCT: item.maCtSanPham,
        tenSanPham: item.tenGiay,
        donGia: Number(item.giaBan.toFixed(2)),
        soLuong: Number(item.soLuong),
        thanhTien: Number(item.thanhTien.toFixed(2)),
        tenSize: item.tenKichThuoc,
        tenMauSac: item.tenMauSac,
        tenThuongHieu: item.tenTH,
        tenChatLieu: item.tenChatLieu,
        anhGiay: item.anhGiay,
        soLuongTonKho: Number(item.soLuongTonKho),
        ngayTao: item.ngayTao ? new Date(item.ngayTao).toISOString() : new Date().toISOString(),
        ngaySua: new Date().toISOString(),
        trangThai: true,
      })),
    };

    console.log('Cập nhật hóa đơn:', JSON.stringify(hoaDonDTO, null, 2));

    await axios.put(`http://localhost:8080/admin/api/hoadon/${hd.idHD}`, hoaDonDTO, {
      withCredentials: true,
      headers: { 'Content-Type': 'application/json; charset=UTF-8' },
    });

    ElMessage.success('Cập nhật sản phẩm trong hóa đơn thành công!');
    this.tinhTongTien(hd);
  } catch (error) {
    console.error('Lỗi khi cập nhật chi tiết hóa đơn:', error.response?.data || error.message);
    ElMessage.error(`Không thể cập nhật sản phẩm: ${error.response?.data?.message || error.message}`);
    throw error;
  }
},
    async xoaHoaDon(hd, retryCount = 3) {
      try {
        await this.checkAuth();
        if (!hd.idHD || isNaN(hd.idHD)) {
          throw new Error('ID hóa đơn không hợp lệ');
        }

        // Hoàn lại số lượng tồn kho cho tất cả sản phẩm trong hóa đơn
        if (hd.sanPhams && hd.sanPhams.length > 0) {
          for (const sp of hd.sanPhams) {
            try {
              // Lấy thông tin sản phẩm chi tiết
              const productResponse = await axios.get(`http://localhost:8080/admin/api/sanphamchitiet/${sp.id}`, {
                withCredentials: true,
              });
              const currentProduct = productResponse.data;
              const newQuantity = Number(currentProduct.soLuong) + Number(sp.soLuong);

              // Cập nhật số lượng tồn kho
              await axios.put(
                `http://localhost:8080/admin/api/sanphamchitiet/${sp.id}/quantity`,
                { soLuong: newQuantity },
                {
                  withCredentials: true,
                  headers: { 'Content-Type': 'application/json' },
                }
              );

              // Xóa chi tiết hóa đơn nếu có idHDCT
              if (sp.idHDCT) {
                await axios.delete(`http://localhost:8080/admin/api/hoadonchitiet/${sp.idHDCT}`, {
                  withCredentials: true,
                });
              }
            } catch (productError) {
              console.error(`Lỗi khi xử lý sản phẩm ${sp.tenGiay} trong hóa đơn ${hd.maHoaDon}:`, productError);
              throw new Error(`Không thể xử lý sản phẩm ${sp.tenGiay}: ${productError.response?.data?.message || productError.message}`);
            }
          }
        }

        // Xóa hóa đơn
        await axios.delete(`http://localhost:8080/admin/api/hoadon/${hd.idHD}`, {
          withCredentials: true,
        });

        // Xóa timeout nếu có
        if (this.timeoutIds && this.timeoutIds.has(hd.idHD)) {
          this.timeoutIds.delete(hd.idHD);
        }

        // Cập nhật danh sách hóa đơn cục bộ
        this.hoaDons = this.hoaDons.filter(item => item.idHD !== hd.idHD);
        this.tabActive = this.hoaDons.length > 0 ? this.hoaDons[0].maHoaDon : '';

        ElMessage.success(`Đã xóa hóa đơn ${hd.maHoaDon} và hoàn lại tồn kho thành công`);
      } catch (error) {
        console.error('xoaHoaDon:', error);
        if (retryCount > 0 && error.response?.status === 401) {
          await this.checkAuth();
          return this.xoaHoaDon(hd, retryCount - 1);
        }
        const errorMessage = error.response?.data?.message || error.message || `Không thể xóa hóa đơn ${hd.maHoaDon}`;
        ElMessage.error(errorMessage);
        throw error; // Ném lỗi để xử lý ở nơi gọi nếu cần
      }
    },

    async giamSoLuong(row, hd) {
      if (!row || row.soLuong <= 1 || this.isActionDisabled) return;
      try {
        this.isActionDisabled = true;
        const newSoLuong = Number(row.soLuong) - 1;

        // Lấy số lượng tồn kho hiện tại từ server
        const productResponse = await axios.get(`http://localhost:8080/admin/api/sanphamchitiet/${row.id}`, {
          withCredentials: true,
        });
        const currentSoLuongTonKho = Number(productResponse.data.soLuong);

        // Cập nhật chi tiết hóa đơn
        const chiTietDTO = {
          idHDCT: row.idHDCT || null,
          idHD: Number(hd.idHD),
          idCtSanPham: Number(row.id),
          idSP: Number(row.idSP),
          maSPCT: row.maCtSanPham,
          tenSanPham: row.tenGiay,
          donGia: Number(row.giaBan.toFixed(2)),
          soLuong: Number(newSoLuong),
          thanhTien: Number((row.giaBan * newSoLuong).toFixed(2)),
          tenSize: row.tenKichThuoc,
          tenMauSac: row.tenMauSac,
          tenThuongHieu: row.tenTH,
          tenChatLieu: row.tenChatLieu,
          anhGiay: row.anhGiay,
          soLuongTonKho: currentSoLuongTonKho + 1,
          ngayTao: row.ngayTao || new Date().toISOString(),
          ngaySua: new Date().toISOString(),
          trangThai: true,
        };

        // Cập nhật chi tiết hóa đơn trên server
        let response;
        if (chiTietDTO.idHDCT) {
          response = await axios.put(`http://localhost:8080/admin/api/hoadonchitiet/${chiTietDTO.idHDCT}`, chiTietDTO, {
            withCredentials: true,
            headers: { 'Content-Type': 'application/json; charset=UTF-8' },
          });
        } else {
          response = await axios.post('http://localhost:8080/admin/api/hoadonchitiet', chiTietDTO, {
            withCredentials: true,
            headers: { 'Content-Type': 'application/json; charset=UTF-8' },
          });
          chiTietDTO.idHDCT = response.data.idHDCT;
        }

        // Cập nhật số lượng tồn kho trên server
        await axios.put(
          `http://localhost:8080/admin/api/sanphamchitiet/${row.id}/quantity`,
          { soLuong: currentSoLuongTonKho + 1 },
          { withCredentials: true, headers: { 'Content-Type': 'application/json' } }
        );

        // Cập nhật dữ liệu cục bộ
        const index = hd.sanPhams.findIndex(sp => sp.id === row.id);
        if (index !== -1) {
          hd.sanPhams[index] = {
            ...hd.sanPhams[index],
            soLuong: chiTietDTO.soLuong,
            thanhTien: chiTietDTO.thanhTien,
            soLuongTonKho: chiTietDTO.soLuongTonKho,
            idHDCT: chiTietDTO.idHDCT,
          };
        }

        // Cập nhật tổng tiền hóa đơn
        await this.capNhatHoaDon(hd, hd.trangThai || 'Chờ thanh toán');
        // Vue.set(row, 'soLuong', newSoLuong);
        // Vue.set(row, 'thanhTien', row.giaBan * newSoLuong);
        this.$forceUpdate();
        ElMessage.success('Giảm số lượng thành công!');
        await this.checkAndToggleShipping(hd);
      } catch (error) {
        console.error('Lỗi khi giảm số lượng:', error);
        ElMessage.error(error.response?.data?.message || 'Không thể giảm số lượng sản phẩm!');
      } finally {
        this.isActionDisabled = false;
      }
    },

    async tangSoLuong(row, hd) {
  if (!row || this.isActionDisabled) return;
  try {
    this.isActionDisabled = true;
    const newSoLuong = Number(row.soLuong) + 1;

    // Lấy số lượng tồn kho hiện tại từ server
    const productResponse = await axios.get(`http://localhost:8080/admin/api/sanphamchitiet/${row.id}`, {
      withCredentials: true,
    });
    const currentSoLuongTonKho = Number(productResponse.data.soLuong);

    // Kiểm tra số lượng tồn kho
    if (currentSoLuongTonKho === 0) {
      throw new Error('Sản phẩm đã hết hàng trong kho!');
    }

    // Cập nhật chi tiết hóa đơn
    const chiTietDTO = {
      idHDCT: row.idHDCT || null,
      idHD: Number(hd.idHD),
      idCtSanPham: Number(row.id),
      idSP: Number(row.idSP),
      maSPCT: row.maCtSanPham,
      tenSanPham: row.tenGiay,
      donGia: Number(row.giaBan.toFixed(2)),
      soLuong: newSoLuong,
      thanhTien: Number((row.giaBan * newSoLuong).toFixed(2)),
      tenSize: row.tenKichThuoc,
      tenMauSac: row.tenMauSac,
      tenThuongHieu: row.tenTH,
      tenChatLieu: row.tenChatLieu,
      anhGiay: row.anhGiay,
      soLuongTonKho: currentSoLuongTonKho - 1, // Cập nhật tồn kho cục bộ
      ngayTao: row.ngayTao || new Date().toISOString(),
      ngaySua: new Date().toISOString(),
      trangThai: true,
    };

    // Gửi yêu cầu cập nhật chi tiết hóa đơn
    let response;
    if (chiTietDTO.idHDCT) {
      response = await axios.put(`http://localhost:8080/admin/api/hoadonchitiet/${chiTietDTO.idHDCT}`, chiTietDTO, {
        withCredentials: true,
        headers: { 'Content-Type': 'application/json; charset=UTF-8' },
      });
    } else {
      response = await axios.post('http://localhost:8080/admin/api/hoadonchitiet', chiTietDTO, {
        withCredentials: true,
        headers: { 'Content-Type': 'application/json; charset=UTF-8' },
      });
      chiTietDTO.idHDCT = response.data.idHDCT;
    }

    // Cập nhật số lượng tồn kho trên server
    await axios.put(
      `http://localhost:8080/admin/api/sanphamchitiet/${row.id}/quantity`,
      { soLuong: currentSoLuongTonKho - 1 },
      { withCredentials: true, headers: { 'Content-Type': 'application/json' } }
    );

    // Cập nhật dữ liệu cục bộ
    const index = hd.sanPhams.findIndex(sp => sp.id === row.id);
    if (index !== -1) {
      hd.sanPhams[index] = {
        ...hd.sanPhams[index],
        soLuong: chiTietDTO.soLuong,
        thanhTien: chiTietDTO.thanhTien,
        soLuongTonKho: chiTietDTO.soLuongTonKho,
        idHDCT: chiTietDTO.idHDCT,
      };
    }

    // Cập nhật tổng tiền hóa đơn
    await this.capNhatHoaDon(hd, hd.trangThai || 'Chờ thanh toán');
    ElMessage.success('Tăng số lượng thành công!');
    await this.checkAndToggleShipping(hd);
  } catch (error) {
    console.error('Lỗi khi tăng số lượng:', error);
    ElMessage.error(error.message || 'Không thể tăng số lượng sản phẩm!');
  } finally {
    this.isActionDisabled = false;
  }
},

    async refreshHoaDonChon(hd) {
      try {
        const response = await axios.get(`http://localhost:8080/admin/api/hoadon/${hd.idHD}`, {
          withCredentials: true,
        });
        const updatedHoaDon = response.data;
        const index = this.hoaDons.findIndex(item => item.idHD === hd.idHD);
        if (index !== -1) {
          this.hoaDons[index] = {
            ...hd,
            sanPhams: updatedHoaDon.chiTietSanPham.map(sp => ({
              id: sp.idCtSanPham,
              idSP: sp.idSP,
              idHDCT: sp.idHDCT,
              maCtSanPham: sp.maSPCT,
              tenGiay: sp.tenSanPham,
              giaBan: Number(sp.donGia),
              soLuong: Number(sp.soLuong),
              soLuongTonKho: Number(sp.soLuongTonKho),
              thanhTien: Number(sp.thanhTien),
              tenKichThuoc: sp.tenSize,
              tenMauSac: sp.tenMauSac,
              tenThuongHieu: sp.tenTH,
              tenChatLieu: sp.tenChatLieu,
              anhGiay: sp.anhGiay,
            })),
            tongTien: Number(updatedHoaDon.tongTien),
            trangThai: updatedHoaDon.trangThai,
          };
          this.$forceUpdate();
        }
      } catch (error) {
        console.error('Lỗi khi làm mới hóa đơn:', error);
        ElMessage.error('Không thể làm mới dữ liệu hóa đơn!');
      }
    },
    async fetchCategories() {
      try {
        await this.checkAuth();
        const response = await axios.get('http://localhost:8080/api/danhmuc', {
          withCredentials: true,
        });
        this.categories = response.data ? response.data.map(item => ({
          value: item.idDM,
          label: item.tenDM,
        })) : [];
      } catch (error) {
        console.error('fetchCategories:', error);
        ElMessage.error('Không thể tải danh sách danh mục');
      }
    },
    async fetchBrands() {
      try {
        await this.checkAuth();
        const response = await axios.get('http://localhost:8080/api/thuonghieu', {
          withCredentials: true,
        });
        this.brands = response.data ? response.data.map(item => ({
          value: item.idTH,
          label: item.tenTH,
        })) : [];
      } catch (error) {
        console.error('fetchBrands:', error);
        ElMessage.error('Không thể tải danh sách thương hiệu');
      }
    },
    async fetchColors() {
      try {
        await this.checkAuth();
        const response = await axios.get('http://localhost:8080/api/mausac', {
          withCredentials: true,
        });
        this.colors = response.data ? response.data.map(item => ({
          value: item.tenMauSac,
          label: item.tenMauSac,
        })) : [];
      } catch (error) {
        console.error('fetchColors:', error);
        ElMessage.error('Không thể tải danh sách màu sắc');
      }
    },
    async fetchMaterials() {
      try {
        await this.checkAuth();
        const response = await axios.get('http://localhost:8080/api/chatlieu', {
          withCredentials: true,
        });
        this.materials = response.data ? response.data.map(item => ({
          value: item.idCL,
          label: item.tenCL,
        })) : [];
      } catch (error) {
        console.error('fetchMaterials:', error);
        ElMessage.error('Không thể tải danh sách chất liệu');
      }
    },
    async fetchPhuongThucThanhToan() {
      try {
        await this.checkAuth();
        const response = await axios.get('http://localhost:8080/admin/api/phuongthucthanhtoan', {
          withCredentials: true,
        });
        this.phuongThucThanhToans = response.data || [];
        console.log('Danh sách phương thức thanh toán:', JSON.stringify(this.phuongThucThanhToans, null, 2));
        if (this.phuongThucThanhToans.length === 0) {
          ElMessage.error('Không có phương thức thanh toán nào được tải từ server!');
        }
      } catch (error) {
        console.error('fetchPhuongThucThanhToan:', error.response?.data || error.message);
        ElMessage.error('Không thể tải danh sách phương thức thanh toán: ' + (error.response?.data?.message || error.message));
        this.phuongThucThanhToans = [];
      }
    },
    async fetchCustomers(page = 0) {
      this.loadingCustomers = true;
      try {
        await this.checkAuth();
        const response = await axios.get('http://localhost:8080/admin/api/khachhang', {
          params: {
            page: page,
            size: this.pageSizeCustomer,
            search: this.customerSearch || '',
          },
          withCredentials: true,
        });
        this.customers = response.data.content ? response.data.content.map(item => ({
          id: item.idKH,
          tenKH: item.tenKH || 'N/A',
          sdt: item.sdt || 'N/A',
          gioiTinh: item.gioiTinh,
          trangThai: item.trangThai,
        })) : [];
        this.totalCustomers = response.data.totalElements || 0;
        this.currentPageCustomer = page + 1;
      } catch (error) {
        console.error('fetchCustomers:', error);
        ElMessage.error('Không thể tải danh sách khách hàng');
        this.customers = [];
        this.totalCustomers = 0;
      } finally {
        this.loadingCustomers = false;
      }
    },
    debounceSearchCustomers: _.debounce(function () {
      this.fetchCustomers(0);
    }, 300),
    searchCustomers() {
      this.debounceSearchCustomers();
    },
    async selectCustomer(customer, hd) {
      try {
        if (!hd || !hd.idHD || !hd.maHoaDon) {
          ElMessage.error('Hóa đơn không hợp lệ, vui lòng chọn lại hóa đơn!');
          return;
        }
        // Gán thông tin khách hàng
        hd.idKhachHang = customer.id;
        hd.khachHang = customer.tenKH;
        hd.customerName = customer.tenKH; // Thêm dòng này nếu backend yêu cầu
        // Đảm bảo trạng thái hợp lệ
        if (!hd.trangThai) hd.trangThai = 'Chờ thanh toán';
        // Gọi cập nhật hóa đơn
        const response = await this.capNhatHoaDon(hd, hd.trangThai);
        // Cập nhật lại object trong hoaDons
        const index = this.hoaDons.findIndex(item => item.idHD === hd.idHD);
        if (index !== -1) {
          this.hoaDons[index] = { ...hd, ...response };
          this.$forceUpdate();
        }
        ElMessage.success(`Đã chọn khách hàng ${customer.tenKH}`);
        this.modalCustomer = false;
      } catch (error) {
        ElMessage.error('Không thể cập nhật khách hàng cho hóa đơn: ' + (error.response?.data?.message || error.message));
      }
    },
    showCustomerModal(hd) {
      console.log('showCustomerModal - hd:', JSON.stringify(hd, null, 2));
      if (!hd || !hd.idHD || !hd.maHoaDon) {
        console.error('showCustomerModal: Hóa đơn không hợp lệ:', hd);
        ElMessage.error('Vui lòng chọn một hóa đơn hợp lệ!');
        return;
      }
      // Kiểm tra xem hd có trong hoaDons không
      const validHoaDon = this.hoaDons.find(item => item.idHD === hd.idHD && item.maHoaDon === hd.maHoaDon);
      if (!validHoaDon) {
        console.error('showCustomerModal: Hóa đơn không tồn tại trong danh sách hoaDons:', hd);
        ElMessage.error('Hóa đơn không còn tồn tại, vui lòng chọn lại!');
        return;
      }
      this.selectedHoaDon = {
        ...validHoaDon,
        trangThai: validHoaDon.trangThai || 'Chờ thanh toán', // Gán mặc định
      };
      console.log('showCustomerModal - selectedHoaDon:', JSON.stringify(this.selectedHoaDon, null, 2));
      this.modalCustomer = true;
      this.customerSearch = '';
      this.fetchCustomers(0);
    },
    async taiLaiDanhSachSanPham() {
      this.productSearchQuery = '';
      this.selectedCategory = '';
      this.selectedBrand = '';
      this.selectedColor = '';
      this.selectedMaterial = '';
      this.pageSanPham = 1;
      await this.fetchSanPhamList();
    },
    async onProductPageChange(page) {
      this.pageSanPham = page;
      await this.fetchSanPhamList();
    },
    async onProductDetailPageChange(page) {
      this.pageSanPhamChiTiet = page;
      await this.fetchSanPhamChiTietList(this.selectedSanPham.id);
    },
    async xoaSanPham(hd, sp) {
      try {
        if (!hd || !hd.idHD || !sp || !sp.idHDCT || !sp.id) {
          throw new Error('Dữ liệu hóa đơn hoặc sản phẩm không hợp lệ!');
        }

        // Hoàn lại số lượng tồn kho
        const productResponse = await axios.get(`http://localhost:8080/admin/api/sanphamchitiet/${sp.id}`, {
          withCredentials: true,
        });
        const currentProduct = productResponse.data;
        const newQuantity = Number(currentProduct.soLuong) + Number(sp.soLuong);

        // Cập nhật số lượng tồn kho trên server
        await axios.put(
          `http://localhost:8080/admin/api/sanphamchitiet/${sp.id}/quantity`,
          { soLuong: newQuantity },
          {
            withCredentials: true,
            headers: { 'Content-Type': 'application/json' },
          }
        );

        // Xóa chi tiết hóa đơn trên server
        await axios.delete(`http://localhost:8080/admin/api/hoadonchitiet/${sp.idHDCT}`, {
          withCredentials: true,
        });

        // Cập nhật danh sách sản phẩm cục bộ
        hd.sanPhams = hd.sanPhams.filter(item => item.idHDCT !== sp.idHDCT);

        // Tính lại tổng tiền hóa đơn
        const totalAmount = hd.sanPhams.reduce((total, item) => {
          return total + (Number(item.donGia) * Number(item.soLuong));
        }, 0);

        ElMessage.success(`Đã xóa sản phẩm ${sp.tenGiay} và hoàn lại ${sp.soLuong} sản phẩm vào tồn kho`);
        this.$forceUpdate();
      } catch (error) {
        console.error('xoaSanPham:', error);
        ElMessage.error(error.response?.data?.message || 'Không thể xóa sản phẩm khỏi hóa đơn!');
      }
    },
    tinhTienHang(hd) {
      return hd.sanPhams ? hd.sanPhams.reduce((sum, sp) => sum + (sp.giaBan * sp.soLuong), 0) : 0;
    },
    tinhTienShip(hd) {
      if (!hd || !hd.sanPhams || !Array.isArray(hd.sanPhams) || !hd.isShipping) return 0;
      const totalQuantity = hd.sanPhams.reduce((sum, sp) => sum + Number(sp.soLuong || 0), 0);
      if (totalQuantity >= 50) return 50000;
      if (totalQuantity >= 30) return 35000;
      if (totalQuantity >= 20) return 25000;
      return 0;
    },
    tinhTongTien(hd) {
      let tongTien = this.tinhTienHang(hd);
      let tienShip = this.tinhTienShip(hd) || 0;

      tongTien = tongTien + (tienShip || 0);
      return Math.max(tongTien, 0); // Đảm bảo tổng tiền không âm
    },
    tongTienHang(hd) {
      let tongTien = this.tinhTienHang(hd);
      return Math.max(tongTien, 0); // Đảm bảo tổng tiền không âm
    },
    async openThanhToan(hd) {
      this.thanhToanHoaDon = hd;
      this.thanhToanTongTien = this.tinhTongTien(hd);
      this.thanhToanTienKhachDua = 0;
      this.thanhToanMaGiaoDich = '';
      this.modalThanhToan = true;
    },
    validateTienKhachDua() {
      if (this.thanhToanTienKhachDua < 0) {
        this.thanhToanTienKhachDua = 0;
      }
    },
    async xacNhanThanhToan() {
  try {
    // Kiểm tra danh sách phương thức thanh toán
    console.log('Danh sách phương thức thanh toán:', JSON.stringify(this.phuongThucThanhToans, null, 2));
    if (!this.phuongThucThanhToans || this.phuongThucThanhToans.length === 0) {
      throw new Error('Danh sách phương thức thanh toán rỗng! Vui lòng kiểm tra API /phuongthucthanhtoan.');
    }
    // Chuẩn bị chi tiết sản phẩm
    const sanPhamChiTietPromises = this.thanhToanHoaDon.sanPhams.map(sp =>
      axios.get(`http://localhost:8080/admin/api/sanphamchitiet/${sp.id}`, {
        withCredentials: true,
      }).then(response => ({
        sp,
        sanPhamChiTiet: response.data,
      }))
    );
    const sanPhamChiTietResults = await Promise.all(sanPhamChiTietPromises);

    this.thanhToanHoaDon.chiTietSanPham = sanPhamChiTietResults.map(({ sp, sanPhamChiTiet }) => ({
      idHDCT: sp.idHDCT || null,
      idCtSanPham: sp.id,
      idSP: sp.idSP,
      maSPCT: sp.maCtSanPham,
      tenSanPham: sp.tenGiay,
      donGia: Number(sp.giaBan.toFixed(2)),
      soLuong: Number(sp.soLuong),
      thanhTien: Number(sp.thanhTien.toFixed(2)),
      tenSize: sp.tenKichThuoc,
      tenMauSac: sp.tenMauSac,
      tenThuongHieu: sp.tenTH,
      tenChatLieu: sp.tenChatLieu,
      anhGiay: sp.anhGiay,
      soLuongTonKho: Number(sanPhamChiTiet.soLuong),
      ngayTao: sp.ngayTao || new Date().toISOString(),
    }));

    const selectedPhuongThuc = this.phuongThucThanhToans.find(pt => pt.ten === phuongThucForId);
    if (!selectedPhuongThuc) {
      throw new Error(`Phương thức thanh toán '${phuongThucForId}' không tồn tại trong danh sách phương thức!`);
    }
    const thanhToanInfo = {
      phuongThuc: this.thanhToanPhuongThuc,
      soTien: this.thanhToanPhuongThuc === 'Tiền mặt' ? this.thanhToanTienKhachDua : this.thanhToanTongTien,
      maGiaoDich: this.thanhToanMaGiaoDich || null,
      ngayThanhToan: new Date().toISOString(),
      idPT: selectedPhuongThuc.idPTT,
    };
    console.log('Thông tin thanh toán:', JSON.stringify(thanhToanInfo, null, 2));

    // Gán idPT và các thông tin khác vào thanhToanHoaDon
    this.thanhToanHoaDon.thanhToan = thanhToanInfo;
    this.thanhToanHoaDon.trangThai = 'Hoàn thành';
    this.thanhToanHoaDon.maGiaoDich = thanhToanInfo.maGiaoDich;
    this.thanhToanHoaDon.idPT = selectedPhuongThuc.idPTT;

    // Log trước khi gọi capNhatHoaDon
    console.log('thanhToanHoaDon trước khi cập nhật:', JSON.stringify(this.thanhToanHoaDon, null, 2));

    // Gọi cập nhật hóa đơn
    await this.capNhatHoaDon(this.thanhToanHoaDon, 'Hoàn thành');
    this.thanhToanLichSu.push(thanhToanInfo);
    this.modalThanhToan = false;
    this.hoaDonIn = { ...this.thanhToanHoaDon };
    this.modalHoaDon = true;
    this.hoaDons = this.hoaDons.filter(hd => hd.maHoaDon !== this.thanhToanHoaDon.maHoaDon);
    this.tabActive = this.hoaDons.length > 0 ? this.hoaDons[0].maHoaDon : '';
    if (this.hoaDonChon && this.hoaDonChon.maHoaDon === this.thanhToanHoaDon.maHoaDon) {
      this.hoaDonChon = null;
    }
    ElMessage.success('Thanh toán thành công!');
  } catch (error) {
    console.error('xacNhanThanhToan:', error);
    ElMessage.error('Không thể xác nhận thanh toán: ' + (error.response?.data?.message || error.message));
  }
},
    closeThanhToanModal() {
      this.modalThanhToan = false;
    },
    formatDate(date) {
      return new Date(date).toLocaleString('vi-VN', {
        day: '2-digit',
        month: '2-digit',
        year: 'numeric',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit',
      });
    },
    async taoHoaDonMoiNgay() {
      this.modalHoaDon = false;
      await this.taoHoaDon();
    },
    inHoaDon() {
      // Tạo nội dung HTML của hóa đơn
      const invoiceContent = `
        <html>
          <head>
            <title>Hóa đơn ${this.hoaDonIn.maHoaDon}</title>
            <style>
              body { font-family: Arial, sans-serif; margin: 20px; }
              .invoice { max-width: 800px; margin: auto; }
              .header { text-align: center; }
              .table { width: 100%; border-collapse: collapse; margin-top: 20px; }
              .table th, .table td { border: 1px solid #ddd; padding: 8px; text-align: left; }
              .table th { background-color: #f2f2f2; }
            </style>
          </head>
          <body>
            <div class="invoice">
              <div class="header">
                <h3>NEXVIBE</h3>
                <div>SĐT: 0123456789</div>
                <div>Email: nexvibeweb@gmail.com</div>
                <div>Địa chỉ: FPT POLYTECHNIC Cơ Sở Trịnh Văn Bô, Nam Từ Liêm, Hà Nội</div>
              </div>
              <h4 style="text-align: center; margin-top: 20px;">HÓA ĐƠN BÁN HÀNG</h4>
              <div>Mã hóa đơn: ${this.hoaDonIn.maHoaDon}</div>
              <div>Ngày tạo: ${this.formatDate(this.hoaDonIn.ngayTao)}</div>
              <div>Khách hàng: ${this.hoaDonIn.khachHang || 'Khách lẻ'}</div>
              <div>Phương thức thanh toán: ${this.hoaDonIn.thanhToan?.phuongThuc || 'N/A'}</div>
              ${this.hoaDonIn.thanhToan?.maGiaoDich ? `<div>Mã giao dịch: ${this.hoaDonIn.thanhToan.maGiaoDich}</div>` : ''}
              <table class="table">
                <thead>
                  <tr>
                    <th>Tên sản phẩm</th>
                    <th>Số lượng</th>
                    <th>Đơn giá</th>
                    <th>Thành tiền</th>
                  </tr>
                </thead>
                <tbody>
                  ${this.hoaDonIn.sanPhams.map(sp => `
                    <tr>
                      <td>${sp.tenGiay}</td>
                      <td>${sp.soLuong}</td>
                      <td>${sp.giaBan != null ? sp.giaBan.toLocaleString() : '0'} VND</td>
                      <td>${sp.giaBan != null ? (sp.giaBan * sp.soLuong).toLocaleString() : '0'} VND</td>
                    </tr>
                  `).join('')}
                </tbody>
              </table>
              <div style="margin-top: 20px;">
                <div>Tổng tiền hàng: ${this.tinhTienHang(this.hoaDonIn).toLocaleString()} VND</div>
                <div><b>Tổng tiền cần thanh toán: ${this.tinhTongTien(this.hoaDonIn).toLocaleString()} VND</b></div>
                ${this.hoaDonIn.thanhToan && this.hoaDonIn.thanhToan.soTien > this.tinhTongTien(this.hoaDonIn) ? `
                  <div><b>Tiền thừa trả lại: ${(this.hoaDonIn.thanhToan.soTien - this.tinhTongTien(this.hoaDonIn)).toLocaleString()} VND</b></div>
                ` : ''}
              </div>
            </div>
          </body>
        </html>
      `;

      // Tạo iframe ẩn để in
      const iframe = document.createElement('iframe');
      iframe.style.display = 'none';
      document.body.appendChild(iframe);
      
      // Viết nội dung hóa đơn vào iframe
      const iframeDoc = iframe.contentDocument || iframe.contentWindow.document;
      iframeDoc.open();
      iframeDoc.write(invoiceContent);
      iframeDoc.close();

      // Tự động lưu file HTML
      try {
        const blob = new Blob([invoiceContent], { type: 'text/html' });
        const url = URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `${this.hoaDonIn.maHoaDon}.html`;
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        URL.revokeObjectURL(url);
      } catch (error) {
        console.error('Lỗi khi lưu hóa đơn:', error);
        ElMessage.error('Không thể lưu hóa đơn!');
      }

      // In hóa đơn và đóng modal
      iframe.onload = () => {
        try {
          iframe.contentWindow.print();
          this.modalHoaDon = false; // Đóng modal sau khi in
          // Xóa iframe sau khi in
          setTimeout(() => {
            document.body.removeChild(iframe);
          }, 1000);
        } catch (error) {
          console.error('Lỗi khi in hóa đơn:', error);
          ElMessage.error('Không thể in hóa đơn!');
          this.modalHoaDon = false; // Đóng modal ngay cả khi có lỗi
          document.body.removeChild(iframe);
        }
      };
    },
  },
};
</script>

<style scoped>
.modern-switch {
    position: relative;
    display: inline-block;
    width: 52px;
    height: 28px;
}

.modern-switch input {
    opacity: 0;
    width: 0;
    height: 0;
}

.modern-switch label {
    position: absolute;
    cursor: pointer;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: #e0e0e0;
    border-radius: 34px;
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
    box-shadow: inset 0 2px 4px rgba(0, 0, 0, 0.1);
}

.modern-switch label:before {
    position: absolute;
    content: "";
    height: 22px;
    width: 22px;
    left: 3px;
    bottom: 3px;
    background: white;
    border-radius: 50%;
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
    box-shadow: 0 2px 6px rgba(0, 0, 0, 0.2);
}

.modern-switch input:checked + label {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    box-shadow: 0 2px 8px rgba(102, 126, 234, 0.4);
}

.modern-switch input:checked + label:before {
    transform: translateX(24px);
}

.modern-switch label:hover {
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.15);
}

.modern-switch input:checked + label:hover {
    box-shadow: 0 2px 12px rgba(102, 126, 234, 0.5);
}

/* Animation cho icon khi toggle */
.modern-switch input:checked + label:after {
    content: "✓";
    position: absolute;
    left: 8px;
    top: 50%;
    transform: translateY(-50%);
    color: white;
    font-size: 12px;
    font-weight: bold;
}
</style>