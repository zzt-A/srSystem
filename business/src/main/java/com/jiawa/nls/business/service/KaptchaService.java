package com.jiawa.nls.business.service;

import com.jiawa.nls.business.exception.BusinessException;
import com.jiawa.nls.business.enums.BusinessExceptionEnum;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

/**
 * 图片验证码服务类
 * 负责从Redis中获取验证码并与用户输入的验证码进行校验
 */
@Service
public class KaptchaService {

    private static final Logger LOG = LoggerFactory.getLogger(KaptchaService.class);

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 校验图片验证码
     * 根据验证码token去Redis中获取缓存的验证码，与用户输入的验证码校验
     * @param code  用户输入的图片验证码
     * @param token 图片验证码的唯一标识（Redis中的key）
     */
    public void validCode(String code, String token) {
        String imageCode = stringRedisTemplate.opsForValue().get(token);
        LOG.info("从redis中获取到的验证码：{}", imageCode);
        if (ObjectUtils.isEmpty(imageCode)) {
            LOG.warn("验证码校验失败，验证码已过期");
            throw new BusinessException(BusinessExceptionEnum.IMAGE_CODE_ERROR);
        }
        if (!imageCode.toLowerCase().equals(code.toLowerCase())) {
            LOG.warn("验证码校验失败，验证码不对");
            throw new BusinessException(BusinessExceptionEnum.IMAGE_CODE_ERROR);
        } else {
            // 验证通过后，移除验证码
            stringRedisTemplate.delete(token);
        }
    }

}