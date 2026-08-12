<template>
  <div class="house-card" @click="goDetail">
    <div class="hc-cover">
      <img :src="house.cover || PLACEHOLDER_IMG" :alt="house.title" loading="lazy" @error="onImgError" />
    </div>
    <div class="hc-info">
      <h3 class="hc-title">{{ house.title }}</h3>
      <p class="hc-meta">
        {{ house.layout || '户型未知' }}
        <template v-if="house.area"> · {{ house.area }}㎡</template>
        <template v-if="house.orientation"> · {{ house.orientation }}</template>
        <template v-if="house.floorInfo"> · {{ house.floorInfo }}</template>
        <template v-if="house.decoration"> · {{ house.decoration }}</template>
      </p>
      <p class="hc-community" v-if="house.communityName">{{ house.communityName }}</p>
      <div class="hc-tags" v-if="house.tags.length || (type === 'rent' && house.rentType)">
        <span v-if="type === 'rent' && house.rentType" class="tag rent-type">{{ house.rentType === 2 ? '合租' : '整租' }}</span>
        <span v-for="t in house.tags" :key="t" class="tag">{{ t }}</span>
      </div>
    </div>
    <div class="hc-price">
      <template v-if="type === 'sell'">
        <div class="p-total">{{ formatWan(house.totalPrice) }}<i>万</i></div>
        <div class="p-unit" v-if="house.unitPrice">{{ house.unitPrice }}元/平</div>
      </template>
      <template v-else>
        <div class="p-total">{{ house.rentPrice ?? '-' }}<i>元/月</i></div>
        <div class="p-unit" v-if="house.deposit">{{ house.deposit }}</div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { PLACEHOLDER_IMG, onImgError, formatWan } from '@/utils'

const props = defineProps({
  house: { type: Object, required: true },
  type: { type: String, default: 'sell' } // sell | rent
})
const router = useRouter()

function goDetail() {
  if (!props.house.id) return
  router.push(`/${props.type}/${props.house.id}`)
}
</script>

<style scoped>
.house-card { display: flex; gap: 16px; background: #fff; border: 1px solid var(--border); border-radius: 6px; padding: 16px; margin-bottom: 12px; cursor: pointer; transition: box-shadow .2s; }
.house-card:hover { box-shadow: 0 6px 20px rgba(0,0,0,.08); }
.hc-cover { width: 200px; height: 140px; flex: none; border-radius: 4px; overflow: hidden; background: #eef1f3; }
.hc-cover img { width: 100%; height: 100%; object-fit: cover; }
.hc-info { flex: 1; min-width: 0; }
.hc-title { font-size: 17px; line-height: 1.4; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.house-card:hover .hc-title { color: var(--green); }
.hc-meta { color: var(--text-sub); margin-top: 8px; }
.hc-community { color: var(--text-light); margin-top: 6px; font-size: 13px; }
.hc-tags { margin-top: 8px; }
.hc-price { flex: none; width: 150px; text-align: right; display: flex; flex-direction: column; justify-content: center; }
.p-total { color: var(--price-red); font-size: 26px; font-weight: 700; }
.p-total i { font-style: normal; font-size: 13px; margin-left: 2px; }
.p-unit { color: var(--text-sub); font-size: 12px; margin-top: 6px; }
</style>
