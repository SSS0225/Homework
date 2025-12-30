// 直接测试智谱AI API
const axios = require('axios');

console.log('直接测试智谱AI API...');
console.log('API地址: https://api.zhipuai.cn/v1/chat/completions');

// 直接调用智谱AI API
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
    },
    timeout: 30000
}).then(response => {
    console.log('✅ 成功！状态码:', response.status);
    console.log('✅ 响应数据:', JSON.stringify(response.data, null, 2));
    console.log('✅ AI回答:', response.data.choices[0].message.content);
}).catch(error => {
    console.log('❌ 失败！');
    if (error.response) {
        console.log('❌ 状态码:', error.response.status);
        console.log('❌ 响应数据:', JSON.stringify(error.response.data, null, 2));
        console.log('❌ 错误消息:', error.response.data.error?.message || '无错误消息');
        console.log('❌ 错误代码:', error.response.data.error?.code || '无错误代码');
    } else if (error.request) {
        console.log('❌ 没有收到响应:', error.request);
    } else {
        console.log('❌ 请求错误:', error.message);
    }
});