import { defineStore } from 'pinia'

export const useAppStore = defineStore('app', () => {
  const sidebarCollapsed = ref(false)
  const device = ref('desktop')

  const toggleSidebar = () => {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  const closeSidebar = () => {
    sidebarCollapsed.value = true
  }

  const toggleDevice = (val) => {
    device.value = val
  }

  return {
    sidebarCollapsed,
    device,
    toggleSidebar,
    closeSidebar,
    toggleDevice
  }
})
