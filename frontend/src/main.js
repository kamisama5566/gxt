import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import axios from 'axios'

const app = createApp(App)

axios.defaults.timeout = 30000

app.use(ElementPlus)
app.use(router)
app.mount('#app')