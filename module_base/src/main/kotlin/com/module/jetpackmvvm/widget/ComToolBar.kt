package com.module.jetpackmvvm.widget

import android.content.Context
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.isVisible
import com.module.jetpackmvvm.R
import com.module.jetpackmvvm.databinding.ViewToolbarComBinding
import com.module.jetpackmvvm.util.DensityUtil

/**
 * 通用标题栏
 */
class ComToolBar : ConstraintLayout {
    var mViewBinding: ViewToolbarComBinding? = null
    var mLayoutContent: ConstraintLayout? = null
    var mIvLeftIcon: ImageView? = null
    var mIvRightIcon: ImageView? = null
    var mIvSecondRightIcon: ImageView? = null
    var mTvTit: TextView? = null
    var mTvRightTit: TextView? = null
    var viewLine: View? = null
    var mTvLeftTit: TextView? = null
    var mTitleBarUnderline: View? = null
    var mIvLeftSecondIcon: ImageView? = null

    var mTitContent: String? = ""
    var mTitSize: Int? = -1
    var leftTit: String? = ""
    var rightTit: String? = ""
    var leftIcon: Drawable? = null
    var rightIcon: Drawable? = null
    var isShowLine: Boolean? = null

    constructor(context: Context) : this(context, null)
    constructor(context: Context, attrs: AttributeSet?) : this(context, attrs, 0)
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context, attrs, defStyleAttr
    ) {
        initTypedArray(context, attrs)
        initView(context)
        init()
    }

    /**
     * 初始化内容
     */
    private fun init() {
        //设置标题
        setTitStr(mTitContent)

        //设置标题大小
        if (mTitSize != -1) {
            setTitSize(resources.getDimension(mTitSize!!))
        }

        //设置左图标
        setLeftIconDrawable(leftIcon)

        //设置右图标
        setRightIconDrawable(rightIcon)

        //设置左文字
        setLeftTitStr(leftTit)

        //设置右文字
        setRightTitStr(rightTit)

        //是否显示下划线
        setLineVisible(isShowLine)

    }

    private fun initView(context: Context) {
        var view = LayoutInflater.from(context).inflate(R.layout.view_toolbar_com, this, true)
        mViewBinding = ViewToolbarComBinding.bind(view)

        mLayoutContent = findViewById(R.id.layout_content)
        mIvLeftIcon = findViewById(R.id.iv_left_icon)                           //左侧图标
        mTvTit = findViewById(R.id.tv_tit)                                      //中间标题
        mIvRightIcon = findViewById(R.id.iv_right_icon)                         //右侧图标
        mIvSecondRightIcon = findViewById(R.id.iv_second_right_icon)            //右侧第二个图标
        mTvRightTit = findViewById(R.id.tv_right)                               //右侧标题
        viewLine = findViewById(R.id.title_bar_underline)                       //下划线
        mTvLeftTit = findViewById(R.id.tv_left_tit)                             //左侧标题
        mTitleBarUnderline = findViewById(R.id.title_bar_underline)             //下划线
        mIvLeftSecondIcon = findViewById(R.id.iv_left_icon_2)                   //左侧第二个图标
    }

    /**
     * 初始化属性
     */
    private fun initTypedArray(context: Context, attrs: AttributeSet?) {
        val typedArray = context.obtainStyledAttributes(attrs, R.styleable.ComToolBar)
        typedArray?.run {
            mTitContent = typedArray.getString(R.styleable.ComToolBar_tit_text)           //标题    内容
            mTitSize = typedArray.getInt(R.styleable.ComToolBar_tit_size, -1)    //标题    大小
            leftTit = typedArray.getString(R.styleable.ComToolBar_tit_left_text)          //左标题  内容
            rightTit = typedArray.getString(R.styleable.ComToolBar_tit_right_text)        //右标题  内容
            leftIcon = typedArray.getDrawable(R.styleable.ComToolBar_left_icon)           //左图标  内容
            rightIcon = typedArray.getDrawable(R.styleable.ComToolBar_right_icon)         //右图标  内容
            isShowLine = typedArray.getBoolean(
                R.styleable.ComToolBar_show_line, false
            )          //是否显示下划线 默认不显示

            recycle()
        }
    }

    /**
     * 设置左侧标题文字
     */
    fun setLeftTitStr(tit: String?): ComToolBar {
        if (!tit.isNullOrEmpty()) {
            mIvLeftIcon?.visibility = GONE
            mTvLeftTit?.visibility = VISIBLE

            mTvLeftTit?.text = tit
        }
        return this
    }

    /**
     * 设置右侧标题文字
     */
    fun setRightTitStr(tit: String?): ComToolBar {
        if (!tit.isNullOrEmpty()) {
            mIvRightIcon?.visibility = GONE
            mTvRightTit?.visibility = VISIBLE

            mTvRightTit?.text = tit
        }
        return this
    }

    /**
     * 设置中间标题的内容
     */
    fun setTitStr(tit: String?): ComToolBar {
        mTvTit?.text = tit ?: ""
        return this
    }

    /**
     * 设置toolBar的背景
     */
    fun setToolBarBackground(rid: Int) {
        mLayoutContent?.setBackgroundColor(rid)
    }

    /**
     * 设置左图标
     */
    fun setLeftIconDrawable(drawable: Drawable?): ComToolBar {
        if (drawable != null) {
            mIvLeftIcon?.visibility = VISIBLE
            mTvLeftTit?.visibility = GONE

            mIvLeftIcon?.setImageDrawable(drawable)
        }
        return this
    }

    /**
     * 设置右图标
     */
    fun setRightIconDrawable(drawable: Drawable?): ComToolBar {
        if (drawable != null) {
            mIvRightIcon?.visibility = VISIBLE
            mTvRightTit?.visibility = GONE

            mIvRightIcon?.setImageDrawable(drawable)

        }
        return this
    }

    /**
     * 设置右图标 可用于清除图片
     */
    fun setRightIconDrawable(resInt: Int): ComToolBar {
        mIvRightIcon?.isVisible = resInt > 0
        mTvRightTit?.visibility = GONE

        mIvRightIcon?.setImageResource(resInt)

        return this
    }

    /**
     * 设置按钮大小
     */
    fun setRightIconSize(width: Float, height: Float): ComToolBar {
        var layoutParams = mIvRightIcon?.layoutParams
        layoutParams?.width = DensityUtil.dip2px(context, width)
        layoutParams?.height = DensityUtil.dip2px(context, height)
        mIvRightIcon?.layoutParams = layoutParams
        return this
    }

    /**
     * 设置按钮大小
     */
    fun setRightIconSizePx(width: Int, height: Int): ComToolBar {
        var layoutParams = mIvRightIcon?.layoutParams
        layoutParams?.width = width
        layoutParams?.height = height
        mIvRightIcon?.layoutParams = layoutParams
        return this
    }

    /**
     * 设置右边的第二个图标的大小
     * @param width Int
     * @param height Int
     * @return ComToolBar
     */
    fun setSecondRightIconSizePx(width: Int, height: Int): ComToolBar {
        var layoutParams = mIvSecondRightIcon?.layoutParams
        layoutParams?.width = width
        layoutParams?.height = height
        mIvSecondRightIcon?.layoutParams = layoutParams
        return this
    }

    fun setTitleClickListener(click: OnClickListener): ComToolBar {
        mTvTit?.setOnClickListener(click)
        return this
    }

    /**
     * 左边按钮的点击事件
     */
    fun setLeftClickListener(click: OnClickListener): ComToolBar {
        mIvLeftIcon?.setOnClickListener(click)
        return this
    }

    /**
     * 左二按钮点击事件
     */
    fun setSecondLeftClickListener(click: OnClickListener): ComToolBar {
        mIvLeftSecondIcon?.setOnClickListener(click)
        return this
    }

    /**
     * 右边按钮的点击事件
     */
    fun setRightIconClickListener(click: OnClickListener): ComToolBar {
        mIvRightIcon?.setOnClickListener(click)
        return this
    }

    /**
     * 右边第二个按钮的点击事件
     */
    fun setSecondRightIconClickListener(click: OnClickListener): ComToolBar {
        mIvSecondRightIcon?.setOnClickListener(click)
        return this
    }

    /**
     * 右边文字的点击事件
     */
    fun setRightTextClickListener(click: OnClickListener): ComToolBar {
        mTvRightTit?.setOnClickListener(click)
        return this
    }
    //</editor-fold>


    //<editor-fold desc="设置文字大小">
    /**
     * 设置中间标题的大小
     */
    fun setTitSize(size: Float): ComToolBar {
        mTvTit?.textSize = size
        return this
    }

    /**
     * 设置右边标题的大小
     */
    fun setLeftTitSize(size: Float): ComToolBar {
        mTvLeftTit?.textSize = size
        return this
    }

    /**
     * 设置右边标题的大小
     */
    fun setRightTitSize(size: Float): ComToolBar {
        mTvRightTit?.textSize = size
        return this
    }

    /**
     * 设置右边标题的颜色
     */
    fun setRightTitColor(color: Int): ComToolBar {
        mTvRightTit?.setTextColor(color)
        return this
    }
    //</editor-fold>


    //<editor-fold desc="获取控件">
    /**
     * 获取中间文字控件
     */
    fun getTitTv(): TextView? {
        return mTvTit
    }


    /**
     * 获取左侧文字控件
     */
    fun getTitLeftTv(): TextView? {
        return mTvLeftTit
    }

    /**
     * 获取右侧文字控件
     */
    fun getTitRightTv(): TextView? {
        return mTvRightTit
    }

    /**
     * 获取左侧图标控件
     */
    fun getLeftIconIv(): ImageView? {
        return mIvLeftIcon;
    }

    /**
     * 获取右侧图标控件
     */
    fun getRightIconIv(): ImageView? {
        return mIvRightIcon;
    }

    fun getSecondRightIconIv(): ImageView? {
        return mIvSecondRightIcon;
    }
    //</editor-fold>

    /**
     * 设置左侧图标是否可见
     */
    fun setLeftIconVisible(isVisible: Boolean): ComToolBar {
        mIvLeftIcon?.visibility = if (isVisible) VISIBLE else INVISIBLE
        return this
    }

    fun setSecondLeftIconVisible(isVisible: Boolean): ComToolBar {
        mIvLeftSecondIcon?.isVisible = isVisible
        return this
    }

    /**
     * 设置右侧图标是否可见
     */
    fun setRightIconVisible(isVisible: Boolean): ComToolBar {
        mIvRightIcon?.visibility = if (isVisible) VISIBLE else GONE
        return this
    }

    /**
     * 设置右侧第二个图标是否可见
     */
    fun setSecondRightIconVisible(isVisible: Boolean): ComToolBar {
        mIvSecondRightIcon?.visibility = if (isVisible) VISIBLE else INVISIBLE
        return this
    }

    /**
     * 设置右侧图标是否可见
     */
    fun setRightTitleVisible(isVisible: Boolean): ComToolBar {
        mTvRightTit?.visibility = if (isVisible) VISIBLE else INVISIBLE
        return this
    }


    /**
     * 设置左侧点击事件和中间标题
     */
    fun setLeftAndTit(click: OnClickListener, tit: String): ComToolBar {
        setLeftClickListener(click)
        setTitStr(tit)
        return this
    }

    /**
     * 是否显示下划线
     */
    fun setLineVisible(showLine: Boolean?) {
        mTitleBarUnderline?.isVisible = showLine ?: false
    }
}