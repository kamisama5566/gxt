<template>
  <footer class="footer">
    <div class="footer-container">
      <div class="footer-content">
        <div class="footer-section">
          <h3>广西旅游</h3>
          <p>探索广西的壮丽山水，感受民族文化的魅力</p>
        </div>
        
        <div class="footer-section">
          <h4>快速链接</h4>
          <router-link to="/">首页</router-link>
          <router-link to="/cities">城市列表</router-link>
        </div>
        
        <div class="footer-section">
          <h4>联系我们</h4>
          <p>📧 contact@guangxi-travel.com</p>
          <p>📞 400-888-8888</p>
        </div>
      </div>
      
      <div class="footer-bottom">
        <p>© 2024 广西旅游管理系统. All rights reserved.</p>
      </div>
    </div>
  </footer>
</template>

<style scoped>
.footer {
  background: linear-gradient(135deg, #1e293b 0%, #0f172a 100%);
  color: #e2e8f0;
  padding: 60px 0 30px;
  margin-top: 80px;
}

.footer-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 40px;
}

.footer-content {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 60px;
  margin-bottom: 40px;
}

.footer-section h3 {
  font-size: 24px;
  margin-bottom: 15px;
  color: #a78bfa;
}

.footer-section h4 {
  font-size: 18px;
  margin-bottom: 15px;
  color: #818cf8;
}

.footer-section p {
  color: #94a3b8;
  margin: 8px 0;
  line-height: 1.6;
}

.footer-section a {
  display: block;
  color: #94a3b8;
  text-decoration: none;
  margin: 8px 0;
  transition: color 0.3s;
}

.footer-section a:hover {
  color: #a78bfa;
}

.footer-bottom {
  text-align: center;
  padding-top: 30px;
  border-top: 1px solid rgba(148, 163, 184, 0.15);
  color: #64748b;
}
</style>
