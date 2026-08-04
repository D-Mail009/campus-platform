/**
 * 全局只加载一次高德 JSAPI，避免多个组件 / 多次展开地图重复插入 <script>
 * 导致 callback 互相覆盖、瓦片灰屏等问题。
 */
let loadPromise = null

const SCRIPT_FLAG = 'data-campus-amap-loader'

export function loadAmapMaps(key) {
  if (typeof window === 'undefined') {
    return Promise.reject(new Error('no window'))
  }
  if (window.AMap) {
    return Promise.resolve()
  }
  if (loadPromise) {
    return loadPromise
  }

  const ours = document.querySelector(`script[${SCRIPT_FLAG}="1"]`)
  const anyAmap = [...document.scripts].find((s) => s.src && s.src.includes('webapi.amap.com/maps'))

  if (anyAmap && !ours) {
    // 页面里已有其它方式引入的高德脚本，只等待 AMap 就绪
    loadPromise = new Promise((resolve, reject) => {
      const timer = setInterval(() => {
        if (window.AMap) {
          clearInterval(timer)
          loadPromise = null
          resolve()
        }
      }, 50)
      setTimeout(() => {
        clearInterval(timer)
        loadPromise = null
        if (window.AMap) {
          resolve()
        } else {
          reject(new Error('高德地图加载超时'))
        }
      }, 20000)
    })
    return loadPromise
  }

  if (ours) {
    loadPromise = new Promise((resolve, reject) => {
      const timer = setInterval(() => {
        if (window.AMap) {
          clearInterval(timer)
          loadPromise = null
          resolve()
        }
      }, 50)
      setTimeout(() => {
        clearInterval(timer)
        loadPromise = null
        if (window.AMap) {
          resolve()
        } else {
          reject(new Error('高德地图加载超时'))
        }
      }, 20000)
    })
    return loadPromise
  }

  loadPromise = new Promise((resolve, reject) => {
    const cb = `__amapJsapi_${Date.now()}`
    window[cb] = () => {
      try {
        delete window[cb]
      } catch {
        /* ignore */
      }
      loadPromise = null
      resolve()
    }
    const script = document.createElement('script')
    script.setAttribute(SCRIPT_FLAG, '1')
    script.async = true
    script.src = `https://webapi.amap.com/maps?v=2.0&key=${encodeURIComponent(key)}&callback=${cb}`
    script.onerror = () => {
      try {
        delete window[cb]
      } catch {
        /* ignore */
      }
      script.remove()
      loadPromise = null
      reject(new Error('高德地图脚本加载失败'))
    }
    document.head.appendChild(script)
  })

  return loadPromise
}
