// 超简单的API测试脚本
const axios = require('axios');

console.log('开始测试AI API...');

axios.post('https://api.zhipuai.cn/v1/chat/completions', {
  model: 'glm-4',
  messages: [
    { role: 'system', content: '你好' },
    { role: 'user', content: '如何创建社团？' }
  ]
}, {
  headers: {
    'Content-Type': 'application/json',
    'Authorization': 'Bearer 5bb2b7bf1d244892b419fab66f67232d.tqUAW3SoAUJzqtc7'
  }
}).then(res => {
  console.log('成功！状态码:', res.status);
  console.log('回答:', res.data.choices[0].message.content.substring(0, 100) + '...');
}).catch(err => {
  console.log('失败！错误:', err.message);
  if (err.response) {
    console.log('状态码:', err.response.status);
    console.log('错误:', JSON.stringify(err.response.data));
  }
});