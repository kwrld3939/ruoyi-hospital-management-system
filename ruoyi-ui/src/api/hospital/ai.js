import request from '@/utils/request'

// 查询AI配置状态（不返回真实API Key）
export function getAiStatus() {
  return request({
    url: '/hospital/ai/status',
    method: 'get'
  })
}

// 生成AI接诊辅助建议
export function generateVisitDraft(data) {
  return request({
    url: '/hospital/ai/visitDraft',
    method: 'post',
    data: data
  })
}

// 智能导诊：根据患者年龄、性别与主诉推荐科室
export function generateTriage(data) {
  return request({
    url: '/hospital/ai/triage',
    method: 'post',
    data: data
  })
}
