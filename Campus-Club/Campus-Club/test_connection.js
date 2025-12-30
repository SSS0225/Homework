// 仅测试API服务器连接
const axios = require('axios');

console.log('测试智谱AI API服务器连接...');

// 先测试DNS解析和连接
axios.get('https://api.zhipuai.cn', {
  timeout: 5000
}).then(res => {
  console.log('✅ 成功连接到API服务器');
  console.log('服务器状态:', res.status);
}).catch(err => {
  console.log('❌ 无法连接到API服务器:', err.message);
  process.exit(1);
});