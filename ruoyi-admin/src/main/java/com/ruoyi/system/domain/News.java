package com.ruoyi.system.domain;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;


/**
 * 新闻文章对象 news
 * 
 * @author ruoyi
 * @date 2025-09-14
 */
public class News extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 新闻ID */
    private String id;

    /** 所属分类ID */
    @Excel(name = "所属分类ID")
    private String categoryId;

    /** 文章标题 */
    @Excel(name = "文章标题")
    private String title;

    /** 文章摘要 */
    @Excel(name = "文章摘要")
    private String summary;

    /** 文章内容 */
    @Excel(name = "文章内容")
    private String content;

    /** 封面图路径 */
    @Excel(name = "封面图路径")
    @TableField("cover_image_url")
    private String coverImageUrl;

    /** 作者名称 */
    @Excel(name = "作者名称")
    private String author;

    /** 发布时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "发布时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date publishTime;

    /** 浏览次数 */
    @Excel(name = "浏览次数")
    private Long viewCount;

    /** 是否置顶 (0=否,1=是) */
    private String isTop;

    /** 状态 (0=草稿,1=已发布) */
    @Excel(name = "状态 (0=草稿,1=已发布)")
    private String status;

    /** 状态 (0=草稿,1=已发布) */
    @Excel(name = "用户ID")
    private String user_id;

    /** 状态 (0=草稿,1=已发布) */
    @Excel(name = "用户名)")
    private String user_name;
    /** 状态 (0=草稿,1=已发布) */
    @Excel(name = "性别)")
    private String sex;

    public String getUser_id() {
        return user_id;
    }

    public void setUser_id(String user_id) {
        this.user_id = user_id;
    }

    public String getUser_name() {
        return user_name;
    }

    public void setUser_name(String user_name) {
        this.user_name = user_name;
    }

    public String getSex() {
        return sex;
    }

    public void setSex(String sex) {
        this.sex = sex;
    }

    public String getPhonenumber() {
        return phonenumber;
    }

    public void setPhonenumber(String phonenumber) {
        this.phonenumber = phonenumber;
    }

    public String getNick_name() {
        return nick_name;
    }

    public void setNick_name(String nick_name) {
        this.nick_name = nick_name;
    }

    /** 状态 (0=草稿,1=已发布) */
    @Excel(name = "电话)")
    private String phonenumber;
    /** 状态 (0=草稿,1=已发布) */
    @Excel(name = "用户名)")
    private String nick_name;


    public void setId(String id)
    {
        this.id = id;
    }

    public String getId() 
    {
        return id;
    }

    public void setCategoryId(String categoryId) 
    {
        this.categoryId = categoryId;
    }

    public String getCategoryId() 
    {
        return categoryId;
    }

    public void setTitle(String title) 
    {
        this.title = title;
    }

    public String getTitle() 
    {
        return title;
    }

    public void setSummary(String summary) 
    {
        this.summary = summary;
    }

    public String getSummary() 
    {
        return summary;
    }

    public void setContent(String content) 
    {
        this.content = content;
    }

    public String getContent() 
    {
        return content;
    }

    public void setCoverImageUrl(String coverImageUrl) 
    {
        this.coverImageUrl = coverImageUrl;
    }

    public String getCoverImageUrl() 
    {
        return coverImageUrl;
    }

    public void setAuthor(String author) 
    {
        this.author = author;
    }

    public String getAuthor() 
    {
        return author;
    }

    public void setPublishTime(Date publishTime) 
    {
        this.publishTime = publishTime;
    }

    public Date getPublishTime() 
    {
        return publishTime;
    }

    public void setViewCount(Long viewCount) 
    {
        this.viewCount = viewCount;
    }

    public Long getViewCount() 
    {
        return viewCount;
    }

    public void setIsTop(String isTop) 
    {
        this.isTop = isTop;
    }

    public String getIsTop() 
    {
        return isTop;
    }

    public void setStatus(String status) 
    {
        this.status = status;
    }

    public String getStatus() 
    {
        return status;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("categoryId", getCategoryId())
            .append("title", getTitle())
            .append("summary", getSummary())
            .append("content", getContent())
            .append("coverImageUrl", getCoverImageUrl())
            .append("author", getAuthor())
            .append("publish_time", getPublishTime())
            .append("update_time", getUpdateTime())
            .append("viewCount", getViewCount())
            .append("isTop", getIsTop())
            .append("status", getStatus())
            .append("user_id", getUser_id())
            .append("user_name", getUser_name())
            .append("nick_name", getNick_name())
            .append("phonenumber", getPhonenumber())
            .append("sex", getSex())
            .toString();
    }
}
