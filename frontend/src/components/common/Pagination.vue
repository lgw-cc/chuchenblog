<template>
  <div class="pagination-container">
    <el-pagination
      v-model:current-page="currentPage"
      v-model:page-size="pageSize"
      :page-sizes="pageSizes"
      :total="total"
      layout="total, sizes, prev, pager, next, jumper"
      background
      @size-change="handleSizeChange"
      @current-change="handlePageChange"
    />
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  total: {
    type: Number,
    default: 0
  },
  pageSizes: {
    type: Array,
    default: () => [10, 20, 50]
  },
  initialPage: {
    type: Number,
    default: 1
  },
  initialPageSize: {
    type: Number,
    default: 10
  }
})

const emit = defineEmits(['page-change', 'size-change'])

const currentPage = ref(props.initialPage)
const pageSize = ref(props.initialPageSize)

watch(currentPage, (newPage) => {
  emit('page-change', newPage)
})

watch(pageSize, (newSize) => {
  emit('size-change', newSize)
})

function handleSizeChange(size) {
  pageSize.value = size
  currentPage.value = 1
  emit('size-change', size)
}

function handlePageChange(page) {
  currentPage.value = page
  emit('page-change', page)
}
</script>

<style scoped>
.pagination-container {
  margin-top: 32px;
  display: flex;
  justify-content: center;
  padding: 20px;
  width: 100%;
  box-sizing: border-box;
}
</style>
