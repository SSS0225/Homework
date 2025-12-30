// 简单的AI API测试脚本
const axios = require('axios');

async function testAiApi() {
  console.log('=== 智谱AI API直接测试 ===\n');
  
  const config = {
    apiKey: '5bb2b7bf1d244892b419fab66f67232d.tqUAW3SoAUJzqtc7',
    model: 'glm-4',
    url: 'https://api.zhipuai.cn/v1/chat/completions'
  };
  
  const question = '如何创建社团？';
  
  try {
    console.log('测试问题:', question);
    console.log('API URL:', config.url);
    console.log('使用模型:', config.model);
    
    const response = await axios.post(config.url, {
      model: config.model,
      messages: [
        { role: 'system', content: '你是一个智能校园社团管理助手，回答要准确、简洁、友好。' },
        { role: 'user', content: question }
      ],
      temperature: 0.7,
      max_tokens: 1000
    }, {
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${config.apiKey}`
      },
      timeout: 30000
    });
    
    console.log('\n✅ API请求成功！');
    console.log('响应状态码:', response.status);
    console.log('回答内容:', response.data.choices[0].message.content);
    
  } catch (error) {
    console.log('\n❌ API请求失败:', error.message);
    
    if (error.response) {
      console.log('响应状态码:', error.response.status);
      console.log('响应数据:', JSON.stringify(error.response.data, null, 2));
      console.log('错误消息:', error.response.data.error?.message);
      console.log('错误代码:', error.response.data.error?.code);
    } else if (error.request) {
      console.log('没有收到响应:', error.request);
    } else {
      console.log('请求配置错误:', error.message);
    }
  }
}

testAiApi();