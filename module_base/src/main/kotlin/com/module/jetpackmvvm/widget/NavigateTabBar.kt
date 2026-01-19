package com.module.jetpackmvvm.widget

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Rect
import android.graphics.drawable.StateListDrawable
import android.os.Bundle
import android.text.TextUtils
import android.util.AttributeSet
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.LayoutRes
import androidx.appcompat.widget.ThemeUtils
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.FragmentTransaction
import com.module.jetpackmvvm.R
import com.module.jetpackmvvm.base.model.NavigateIconBean

class NavigateTabBar @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr), View.OnClickListener {
    private val MAX_COUNT = 99
    private val P_BUNDLE_DATA_STR = "p_bundle_data_str" //bundle data的key

    private val mViewHolderList: MutableList<ViewHolder>?
    private var mTabSelectListener: OnTabSelectedListener? = null
    private var mFragmentActivity: FragmentActivity? = null
    private var mCurrentTag: String? = null
    private var mRestoreTag: String? = null

    /*主内容显示区域View的id*/
    private var mMainContentLayoutId: Int

    /*选中的Tab文字颜色*/
    private var mSelectedTextColor: ColorStateList? = null

    /*正常的Tab文字颜色*/
    private var mNormalTextColor: ColorStateList?

    /*Tab文字的颜色*/
    private val mTabTextSize: Float

    /*默认选中的tab index*/
    private var mDefaultSelectedTab = 0

    /*当前选中的tab index*/
    private var mCurrentSelectedTab = 0

    //是够显示圆角背景图
    private var mIsRoundBg = false

    init {
        val typedArray =
            context.theme.obtainStyledAttributes(attrs, R.styleable.NavigateTabBar, 0, 0)

        val tabTextColor =
            typedArray.getColorStateList(R.styleable.NavigateTabBar_navigateTabTextColor)
        val selectedTabTextColor =
            typedArray.getColorStateList(R.styleable.NavigateTabBar_navigateTabSelectedTextColor)

        mTabTextSize =
            typedArray.getDimensionPixelSize(R.styleable.NavigateTabBar_navigateTabTextSize, 0)
                .toFloat()
        mMainContentLayoutId = typedArray.getResourceId(R.styleable.NavigateTabBar_containerId, 0)
        mNormalTextColor =
            tabTextColor ?: context.getResources().getColorStateList(R.color.c_a0a0ab)

        if (selectedTabTextColor != null) {
            mSelectedTextColor = selectedTabTextColor
        } else {
            val typedValue = TypedValue()
            context.getTheme().resolveAttribute(android.R.attr.colorPrimary, typedValue, true)
            mSelectedTextColor = context.getResources().getColorStateList(typedValue.resourceId)
        }

        typedArray.recycle()
        mViewHolderList = ArrayList<ViewHolder>()
    }

    /**
     * 默认的tab布局
     * @param frameLayoutClass
     * @param tabParam
     */
    fun addTab(frameLayoutClass: Class<*>, tabParam: TabParam) {
        innerAddTab(frameLayoutClass, tabParam, R.layout.view_comui_tab)
    }

    /**
     * 自定义的tab布局
     * @param frameLayoutClass
     * @param tabParam
     * @param layout
     */
    fun addTab(frameLayoutClass: Class<*>, tabParam: TabParam, @LayoutRes layout: Int) {
        innerAddTab(frameLayoutClass, tabParam, layout)
    }

    private fun innerAddTab(
        frameLayoutClass: Class<*>, tabParam: TabParam, @LayoutRes layout: Int
    ) {
        val defaultLayout = layout
        if (TextUtils.isEmpty(tabParam.title) && tabParam.titleStringRes != 0) {
            tabParam.title = context.getString(tabParam.titleStringRes)
        }

        val view = LayoutInflater.from(getContext()).inflate(defaultLayout, null)
        view.setFocusable(true)

        val holder = ViewHolder()

        holder.tabIndex = mViewHolderList?.size ?: 0

        holder.fragmentClass = frameLayoutClass
        holder.tag = frameLayoutClass.name
        holder.pageParam = tabParam

        holder.tabIcon = view.findViewById<ImageView>(R.id.tab_icon)
        holder.tabTitle = view.findViewById<TextView?>(R.id.tab_title)

        if (TextUtils.isEmpty(tabParam.title) || !tabParam.isShowTit) {
            holder.tabTitle?.visibility = GONE
        } else {
            holder.tabTitle?.text = tabParam.title
        }

        if (mTabTextSize != 0f) {
            holder.tabTitle?.setTextSize(TypedValue.COMPLEX_UNIT_PX, mTabTextSize)
        }
        if (mNormalTextColor != null) {
            holder.tabTitle?.setTextColor(mNormalTextColor)
        }

        if (!TextUtils.isEmpty(tabParam.bundleData)) {
            holder.bundleData = tabParam.bundleData
        }

        if (tabParam.backgroundColor > 0) {
            view.setBackgroundResource(tabParam.backgroundColor)
        }

        //用于动态修改Icon没选中问题
        if (TextUtils.equals(mCurrentTag, holder.tag)) {
            holder.tabTitle?.setTextColor(mSelectedTextColor)
            if (tabParam.iconSelectedResId > 0) {
                if (tabParam.isBackground) {
                    setPressIcon(holder)
                    //                    holder.tabIcon.setBackgroundResource(tabParam.iconResId);
                } else {
                    holder.tabIcon?.setImageResource(tabParam.iconSelectedResId)
                }

//                showOnlineSelectedIcon(tabParam, holder)
            }
        } else {
            holder.tabTitle?.setTextColor(mNormalTextColor)
            if (tabParam.iconResId > 0) {
                if (tabParam.isBackground) {
                    setPressIcon(holder)
                    //                    holder.tabIcon.setBackgroundResource(tabParam.iconResId);
                } else {
                    holder.tabIcon?.setImageResource(tabParam.iconResId)
                }

                //显示在线pic或Gif
//                showOnlineUnSelectedIcon(tabParam, holder)
            } else {
                holder.tabIcon?.setVisibility(INVISIBLE)
            }
        }

        if (tabParam.iconResId > 0 && tabParam.iconSelectedResId > 0) {
            view.tag = holder
            view.setOnClickListener(this)
            mViewHolderList?.add(holder)
        }

        addView(view, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, 1.0f))
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (mMainContentLayoutId == 0) {
            throw RuntimeException("mFrameLayoutId Cannot be 0")
        }
        if (mViewHolderList?.size == 0) {
            return
        }
        if (context !is FragmentActivity) {
            throw RuntimeException("parent activity must is extends FragmentActivity")
        }
        mFragmentActivity = context as FragmentActivity?
        var defaultHolder: ViewHolder? = null
        hideAllFragment()
        if (!TextUtils.isEmpty(mRestoreTag)) {
            mViewHolderList?.forEach { holder ->
                if (TextUtils.equals(mRestoreTag, holder.tag)) {
                    defaultHolder = holder
                    mRestoreTag = null
                }
            }
        } else {
            defaultHolder = mViewHolderList?.get(mDefaultSelectedTab)
        }

        showFragment(defaultHolder)
    }

    override fun onClick(v: View) {
        val objectTag = v.tag
        if (objectTag != null && objectTag is ViewHolder) {
            val holder = v.tag as ViewHolder
            if (mTabSelectListener != null) {
                mTabSelectListener?.onTabSelected(holder)
            }
        }
    }

    /**
     * 显示 holder 对应的 fragment
     *
     * @param holder
     */
    fun showFragment(holder: ViewHolder?) {
        holder?.takeIf { mFragmentActivity != null }?.let {
            val transaction = mFragmentActivity!!.supportFragmentManager.beginTransaction()
            if (isFragmentShown(transaction, it.tag)) {
                return
            }
            setCurrSelectedTabByTag(it.tag)
            var fragment = mFragmentActivity!!.supportFragmentManager.findFragmentByTag(it.tag)
            if (fragment == null) {
                fragment = getFragmentInstance(it.tag)
                fragment?.let { frag ->
                    putBundleString(holder, frag)
                    transaction.add(mMainContentLayoutId, frag, it.tag)
                }
            } else {
                putBundleString(it, fragment)
                transaction.show(fragment)
            }
            transaction.commitAllowingStateLoss()
            mCurrentSelectedTab = it.tabIndex
        }
    }

    private fun putBundleString(holder: ViewHolder, fragment: Fragment) {
        if (!TextUtils.isEmpty(holder.bundleData)) {
            val bundle = Bundle()
            bundle.putString(P_BUNDLE_DATA_STR, holder.bundleData)
            fragment.setArguments(bundle)
        }
    }

    val currSelectFragment: Fragment?
        get() {
            return mFragmentActivity?.supportFragmentManager?.findFragmentByTag(mCurrentTag)
        }

    private fun isFragmentShown(transaction: FragmentTransaction, newTag: String?): Boolean {
        if (TextUtils.equals(newTag, mCurrentTag)) {
            return true
        }

        if (TextUtils.isEmpty(mCurrentTag)) {
            return false
        }

        val fragment = mFragmentActivity?.supportFragmentManager?.findFragmentByTag(mCurrentTag)
        if (fragment != null && !fragment.isHidden) {
            transaction.hide(fragment)
        }

        return false
    }

    /*设置当前选中tab的图片和文字颜色*/
    private fun setCurrSelectedTabByTag(tag: String?) {
        if (TextUtils.equals(mCurrentTag, tag)) {
            return
        }

        mViewHolderList?.forEach { holder ->
            if (TextUtils.equals(mCurrentTag, holder.tag)) {
                if (holder.pageParam?.isBackground == true) {
                    setPressIcon(holder)
                } else {
                    holder.pageParam?.iconResId?.let {
                        holder.tabIcon?.setImageResource(it)
                    }
                }

//                showOnlineUnSelectedIcon(holder.pageParam, holder)
                holder.tabTitle?.setTextColor(mNormalTextColor)
            } else if (TextUtils.equals(tag, holder.tag)) {
                if (holder.pageParam?.isBackground == true) {
                    setPressIcon(holder)
                } else {
                    holder.pageParam?.iconSelectedResId?.let {
                        holder.tabIcon?.setImageResource(it)
                    }
                }

//                showOnlineSelectedIcon(holder.pageParam, holder)
                holder.tabTitle?.setTextColor(mSelectedTextColor)
            }
        }
        mCurrentTag = tag
    }

    fun getFragmentInstance(tag: String?): Fragment? {
        var fragment: Fragment? = null
        mViewHolderList?.let {
            for (holder in it) {
                if (TextUtils.equals(tag, holder.tag)) {
                    try {
                        fragment =
                            Class.forName(holder.fragmentClass?.getName()).newInstance() as Fragment
                    } catch (e: InstantiationException) {
                        e.printStackTrace()
                    } catch (e: IllegalAccessException) {
                        e.printStackTrace()
                    } catch (e: ClassNotFoundException) {
                        e.printStackTrace()
                    }
                    break
                }
            }
        }

        return fragment
    }

    val tradeViewHolder: ViewHolder?
        get() = mViewHolderList?.get(2)

    private fun hideAllFragment() {
        mViewHolderList?.takeIf { it.isNotEmpty() }?.let {
            val transaction = mFragmentActivity?.supportFragmentManager?.beginTransaction()
            it.forEach { holder ->
                val fragment =
                    mFragmentActivity?.supportFragmentManager?.findFragmentByTag(holder.tag)
                if (fragment != null && !fragment.isHidden()) {
                    transaction?.hide(fragment)
                }
            }
            transaction?.commitAllowingStateLoss()
        }
    }

    fun setSelectedTabTextColor(selectedTextColor: ColorStateList?) {
        mSelectedTextColor = selectedTextColor
    }

    fun setSelectedTabTextColor(color: Int) {
        mSelectedTextColor = ColorStateList.valueOf(color)
    }

    fun setTabTextColor(color: ColorStateList?) {
        mNormalTextColor = color
    }

    fun setTabTextColor(color: Int) {
        mNormalTextColor = ColorStateList.valueOf(color)
    }

    fun setFrameLayoutId(frameLayoutId: Int) {
        mMainContentLayoutId = frameLayoutId
    }

    fun onRestoreInstanceState(savedInstanceState: Bundle?) {
        if (savedInstanceState != null) {
            mRestoreTag = savedInstanceState.getString(KEY_CURRENT_TAG)
        }
    }

    fun onSaveInstanceState(outState: Bundle) {
        outState.putString(KEY_CURRENT_TAG, mCurrentTag)
    }

    class ViewHolder {
        var tag: String? = null
        var pageParam: TabParam? = null
        var tabIcon: ImageView? = null
        var tabTitle: TextView? = null
        var tabCount: TextView? = null
        var fragmentClass: Class<*>? = null
        var tabIndex: Int = 0
        var bundleData: String? = null
    }


    class TabParam {
        var backgroundColor: Int = 0
        var iconResId: Int
        var iconSelectedResId: Int
        var titleStringRes: Int = 0
        var title: String? = null
        var isShowTit: Boolean = true
        var iconBean: NavigateIconBean? = null

        //Icon设置为背景,为了按下有点击效果
        var isBackground: Boolean = false
        var bundleData: String? = null

        constructor(iconResId: Int, iconSelectedResId: Int, title: String?) {
            this.iconResId = iconResId
            this.iconSelectedResId = iconSelectedResId
            this.title = title
        }

        constructor(iconResId: Int, iconSelectedResId: Int, title: String?, isShowTit: Boolean) {
            this.iconResId = iconResId
            this.iconSelectedResId = iconSelectedResId
            this.title = title
            this.isShowTit = isShowTit
        }

        constructor(
            iconResId: Int,
            iconSelectedResId: Int,
            title: String?,
            isShowTit: Boolean,
            bundleData: String?
        ) {
            this.iconResId = iconResId
            this.iconSelectedResId = iconSelectedResId
            this.title = title
            this.isShowTit = isShowTit
            this.bundleData = bundleData
        }

        constructor(iconResId: Int, iconSelectedResId: Int, titleStringRes: Int) {
            this.iconResId = iconResId
            this.iconSelectedResId = iconSelectedResId
            this.titleStringRes = titleStringRes
        }

        constructor(
            backgroundColor: Int, iconResId: Int, iconSelectedResId: Int, titleStringRes: Int
        ) {
            this.backgroundColor = backgroundColor
            this.iconResId = iconResId
            this.iconSelectedResId = iconSelectedResId
            this.titleStringRes = titleStringRes
        }

        constructor(backgroundColor: Int, iconResId: Int, iconSelectedResId: Int, title: String?) {
            this.backgroundColor = backgroundColor
            this.iconResId = iconResId
            this.iconSelectedResId = iconSelectedResId
            this.title = title
        }

        /**
         * 动态的Tab icon
         */
        constructor(
            iconResId: Int,
            iconSelectedResId: Int,
            title: String?,
            isBackground: Boolean,
            iconBean: NavigateIconBean?
        ) {
            this.iconResId = iconResId
            this.iconSelectedResId = iconSelectedResId
            this.title = title
            this.isBackground = isBackground
            this.iconBean = iconBean
        }
    }


    interface OnTabSelectedListener {
        fun onTabSelected(holder: ViewHolder?)
    }

    fun setTabSelectListener(tabSelectListener: OnTabSelectedListener?) {
        mTabSelectListener = tabSelectListener
    }

    fun setDefaultSelectedTab(index: Int) {
        mViewHolderList?.takeIf { index >= 0 && index < it.size }?.let {
            mDefaultSelectedTab = index
        }
    }

    var currentSelectedTab: Int
        get() = mCurrentSelectedTab
        set(index) {
            mViewHolderList?.takeIf { index >= 0 && index < it.size }?.let {
                showFragment(it[index])
            }
        }

    val currentShowFragment: Fragment?
        get() = getFragmentInstance(mCurrentTag)

    fun getViewHolderList(index: Int): ViewHolder? {
        return mViewHolderList?.get(index)
    }

    fun setCountDot(index: Int, count: Int) {
        mViewHolderList?.takeIf { index >= 0 && index < it.size }?.let {
            val holder = it[index]
            if (holder.tabCount != null) {
                if (count <= 0) {
                    holder.tabCount?.visibility = GONE
                    return
                }
                holder.tabCount?.visibility = VISIBLE
                var countInfo = count.toString() + ""
                if (count > MAX_COUNT) { //数量大于99显示99+
                    countInfo = "$MAX_COUNT+"
                }
                holder.tabCount?.text = countInfo
            }
        }
    }

    @SuppressLint("DrawAllocation")
    override fun onDraw(canvas: Canvas) {
        if (mIsRoundBg) {
            //如果导航栏需要特殊的背景可以在这里设置图片
//            val bitmap = BitmapFactory.decodeResource(getResources(), R.mipmap.icon_home_navigator)
//            val rectIn = Rect(0, 0, bitmap.getWidth(), bitmap.getHeight())
//            val rectOut = Rect(0, 0, width, height)
//
//            canvas.drawBitmap(bitmap, rectIn, rectOut, null)
        }
        super.onDraw(canvas)
    }


    /**
     * 显示未选中的在线的icon
     * @param tabParam
     * @param holder
     */
//    private fun showOnlineUnSelectedIcon(tabParam: TabParam?, holder: ViewHolder?) {
//        try {
//            tabParam?.iconBean?.let {
//                if (it.isShow) {
//                    if (it.iconIsPic()) {
//                        val sld = StateListDrawable()
//                        Glide.with(this).asBitmap().load(tabParam.iconBean?.selectedIcon)
//                            .apply(this.glideOptionSelected)
//                            .into(object : SimpleTarget<Bitmap?>(SIZE_ORIGINAL, SIZE_ORIGINAL) {
//                                override fun onResourceReady(
//                                    resource: Bitmap, transition: Transition<in Bitmap?>?
//                                ) {
//                                    onGlideSelectedResReady(resource, holder, sld, tabParam)
//                                }
//
//                                override fun onLoadFailed(errorDrawable: Drawable?) {
//                                    super.onLoadFailed(errorDrawable)
//                                    onGlideSelectedResReady(null, holder, sld, tabParam)
//                                }
//                            })
//                    } else if (it.iconIsGif()) {
//                        holder?.tabIcon?.let { tabIcon ->
//                            Glide.with(this).asGif().load(tabParam.iconBean?.unSelectedIcon)
//                                .apply(this.glideOptionUnselect).into(tabIcon)
//                            tabIcon.setBackgroundResource(0)
//                        }
//                    }
//                }
//            }
//        } catch (e: Exception) {
//            Logger.e(e.toString())
//        }
//    }

    /**
     * 显示选中的在线的icon
     * @param tabParam
     * @param holder
     */
//    private fun showOnlineSelectedIcon(tabParam: TabParam?, holder: ViewHolder?) {
//        try {
//            tabParam?.iconBean?.takeIf { it.isShow }?.let {
//                if (it.iconIsPic()) {
//                    val sld = StateListDrawable()
//                    Glide.with(this).asBitmap().load(it.selectedIcon)
//                        .apply(this.glideOptionSelected)
//                        .into(object : SimpleTarget<Bitmap?>(SIZE_ORIGINAL, SIZE_ORIGINAL) {
//                            override fun onResourceReady(
//                                resource: Bitmap, transition: Transition<in Bitmap?>?
//                            ) {
//                                onGlideSelectedResReady(resource, holder, sld, tabParam)
//                            }
//
//                            override fun onLoadFailed(errorDrawable: Drawable?) {
//                                super.onLoadFailed(errorDrawable)
//                                onGlideSelectedResReady(null, holder, sld, tabParam)
//                            }
//                        })
//                } else if (it.iconIsGif()) {
//                    holder?.tabIcon?.let { tabIcon ->
//                        Glide.with(this).asGif().load(tabParam.iconBean?.selectedIcon)
//                            .apply(this.glideOptionSelected).into(tabIcon)
//                        tabIcon.setBackgroundResource(0)
//                    }
//
//
//                }
//            }
//        } catch (e: Exception) {
//            Logger.e(e.toString())
//        }
//    }

//    private fun onGlideSelectedResReady(
//        resource: Bitmap?, holder: ViewHolder?, sld: StateListDrawable, tabParam: TabParam
//    ) {
//        var drawable = ConvertUtils.bitmap2Drawable(resource)
//        if (drawable == null) {
//            holder?.pageParam?.iconSelectedResId?.let {
//                drawable = ContextCompatUtils.getDrawable(it)
//            }
//        }
//
//        if (drawable == null) {
//            return
//        }
//
//        sld.addState(intArrayOf(R.attr.state_selected), drawable)
//        sld.addState(intArrayOf(R.attr.state_pressed), drawable)
//
//        Glide.with(context).asBitmap().apply(this.glideOptionUnselect)
//            .load(tabParam.iconBean?.unSelectedIcon)
//            .into(object : SimpleTarget<Bitmap?>(SIZE_ORIGINAL, SIZE_ORIGINAL) {
//                override fun onResourceReady(
//                    resource: Bitmap, transition: Transition<in Bitmap?>?
//                ) {
//                    onGlideUnSelectResReady(resource, holder, sld)
//                }
//
//                override fun onLoadFailed(errorDrawable: Drawable?) {
//                    super.onLoadFailed(errorDrawable)
//                    onGlideUnSelectResReady(null, holder, sld)
//                }
//            })
//    }

//    private fun onGlideUnSelectResReady(
//        resource: Bitmap?, holder: ViewHolder?, sld: StateListDrawable
//    ) {
//        var drawable = ConvertUtils.bitmap2Drawable(resource)
//        if (drawable == null) {
//            holder?.pageParam?.iconResId?.let {
//                drawable = ContextCompatUtils.getDrawable(it)
//            }
//        }
//        if (drawable != null) {
//            sld.addState(intArrayOf(R.attr.state_enabled), drawable)
//            sld.addState(intArrayOf(), drawable)
//            holder?.tabIcon?.setImageDrawable(sld)
//        }
//    }

    /**
     * 动态修改tab的时候要清楚原来的数据
     */
    fun cleanAllViewHolder() {
        mViewHolderList?.clear()
    }

//    val glideOptionUnselect: RequestOptions
//        get() = RequestOptions().placeholder(R.mipmap.icon_mall_unselect)
//            .error(R.mipmap.icon_mall_unselect)
//    val glideOptionSelected: RequestOptions
//        get() = RequestOptions().placeholder(R.mipmap.icon_mall_select)
//            .error(R.mipmap.icon_mall_select)


    /**
     * 刷新背景
     * @param isRound
     */
    fun refreshBg(isRound: Boolean) {
        mIsRoundBg = isRound
        requestLayout()
    }

    /**
     * 设置tab点击有选中效果
     * @param holder
     */
    @SuppressLint("UseCompatLoadingForDrawables")
    private fun setPressIcon(holder: ViewHolder?) {
        holder?.pageParam?.let {
            val sld = StateListDrawable()
            sld.addState(
                intArrayOf(android.R.attr.state_pressed), context.getDrawable(it.iconSelectedResId)
            )
            sld.addState(
                intArrayOf(android.R.attr.state_selected), context.getDrawable(
                    it.iconSelectedResId
                )
            )
            sld.addState(
                intArrayOf(android.R.attr.state_enabled), context.getDrawable(it.iconResId)
            )
            sld.addState(intArrayOf(), context.getDrawable(it.iconResId))
            holder.tabIcon?.setImageDrawable(sld)
        }
    }

    companion object {
        private const val KEY_CURRENT_TAG = "com.startsmake.template.currentTag"
    }
}
