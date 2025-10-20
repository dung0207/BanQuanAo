```vue
<template>
  <router-link :to="`/products/${product.idSP}`" class="card h-100 product-card border-0 shadow-sm text-decoration-none">
    <img 
      :src="representativeImage || '@/assets/placeholder-image.png'" 
      class="card-img-top" 
      :alt="product.tenSP || 'Không có tên'"
    >
    <div class="card-body d-flex flex-column">
      <h5 class="card-title flex-grow-1">
        <span class="text-dark product-name">
          {{ product.tenSP || 'Không có tên' }}
        </span>
      </h5>
      
      <p class="card-text fw-bold text-danger fs-5 mb-2">
        <span v-if="product.gia !== undefined && product.gia !== null">
          {{ product.gia.toLocaleString('vi-VN') }}đ
        </span>
        <span v-else>Liên hệ</span>
      </p>

      <!-- Available Colors -->
      <div v-if="availableColors.length > 0" class="mb-2">
        <small class="text-muted d-block mb-1">Màu sắc:</small>
        <div class="d-flex flex-wrap gap-1">
          <span 
            v-for="color in availableColors.slice(0, 4)" 
            :key="color"
            class="badge bg-light text-dark border small-badge"
            :title="color"
          >
            {{ color }}
          </span>
          <span v-if="availableColors.length > 4" class="badge bg-secondary small-badge">
            +{{ availableColors.length - 4 }}
          </span>
        </div>
      </div>

      <!-- Available Sizes -->
      <div v-if="availableSizes.length > 0" class="mb-2">
        <small class="text-muted d-block mb-1">Kích thước:</small>
        <div class="d-flex flex-wrap gap-1">
          <span 
            v-for="size in availableSizes.slice(0, 4)" 
            :key="size"
            class="badge bg-light text-dark border small-badge"
            :title="size"
          >
            {{ size }}
          </span>
          <span v-if="availableSizes.length > 4" class="badge bg-secondary small-badge">
            +{{ availableSizes.length - 4 }}
          </span>
        </div>
      </div>
    </div>
  </router-link>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import axios from 'axios';

const props = defineProps({
  product: {
    type: Object,
    required: true
  }
});

const variants = ref([]);
const representativeImage = ref(null);
const loading = ref(false);

// API Base URL
const API_BASE_URL = 'http://localhost:8080/api';

// Computed properties for colors and sizes
const availableColors = computed(() => {
  const colors = variants.value
    .filter(variant => variant.trangThai && variant.soLuong > 0)
    .map(variant => variant.tenMauSac)
    .filter(color => color);
  return [...new Set(colors)]; // Loại bỏ trùng lặp
});

const availableSizes = computed(() => {
  const sizes = variants.value
    .filter(variant => variant.trangThai && variant.soLuong > 0)
    .map(variant => variant.tenSize)
    .filter(size => size);
  return [...new Set(sizes)]; // Loại bỏ trùng lặp
});

const totalStock = computed(() => {
  return variants.value
    .filter(variant => variant.trangThai)
    .reduce((total, variant) => total + (variant.soLuong || 0), 0);
});

const hasStock = computed(() => totalStock.value > 0);

const stockText = computed(() => {
  if (totalStock.value === 0) return 'Hết hàng';
  if (totalStock.value < 10) return `${totalStock.value} sản phẩm`;
  return 'Còn hàng';
});

const stockClass = computed(() => {
  if (totalStock.value === 0) return 'text-danger small';
  if (totalStock.value < 10) return 'text-warning small';
  return 'text-success small';
});

// Load product variants and representative image
const loadVariants = async () => {
  if (!props.product?.idSP) return;
  
  loading.value = true;
  try {
    // Lấy danh sách biến thể
    const response = await axios.get(`${API_BASE_URL}/sanphamchitiet/bySanPham/${props.product.idSP}`);
    variants.value = response.data || [];

    // Lấy ảnh đại diện từ biến thể đầu tiên có ảnh daiDien = 1
    for (const variant of variants.value) {
      if (variant.imageLinks && variant.imageLinks.length > 0) {
        // Ưu tiên ảnh có daiDien = 1 từ API
        const repImage = variant.imageLinks.find(link => link.includes('daiDien=1')) || variant.linkAnhDauTien;
        if (repImage) {
          representativeImage.value = repImage;
          break;
        }
      }
    }
    // Nếu không tìm thấy ảnh đại diện, sử dụng placeholder
    if (!representativeImage.value) {
      representativeImage.value = '@/assets/placeholder-image.png';
    }
  } catch (error) {
    console.error('Lỗi khi tải biến thể sản phẩm hoặc ảnh:', error);
    variants.value = [];
    representativeImage.value = '@/assets/placeholder-image.png';
  } finally {
    loading.value = false;
  }
};

// Load variants khi component được mount
onMounted(() => {
  loadVariants();
});
</script>

<style scoped>
.product-card { 
  transition: transform 0.2s ease-in-out, box-shadow 0.2s ease-in-out; 
}
.product-card:hover { 
  transform: translateY(-5px); 
  box-shadow: 0 .5rem 1rem rgba(0,0,0,.15)!important; 
}
.product-name {
  transition: color 0.2s ease-in-out;
}
.product-name:hover {
  color: #0d6efd !important;
}
.card-img-top {
  aspect-ratio: 1 / 1;
  object-fit: cover;
}
.small-badge {
  font-size: 0.7rem;
  padding: 0.25em 0.5em;
}
.loading {
  opacity: 0.7;
}
</style>
```