package cc.ioctl.tmoe.hook.func

import cc.ioctl.tmoe.base.annotation.FunctionHookEntry
import cc.ioctl.tmoe.hook.base.CommonDynamicHook
import cc.ioctl.tmoe.util.Initiator
import com.github.kyuubiran.ezxhelper.utils.findMethod
import com.github.kyuubiran.ezxhelper.utils.hookReturnConstant
import com.github.kyuubiran.ezxhelper.utils.tryOrLogFalse

@FunctionHookEntry
object FuckTrackingHook : CommonDynamicHook() {
    override fun initOnce(): Boolean = tryOrLogFalse {
        if (!isEnabled) return@tryOrLogFalse

        // Telegram >= 13.x moved logSponsoredClicked(TL_sponsoredMessage) into
        // org.telegram.messenger.video.VideoAds, which is kept un-obfuscated by the
        // proguard rules. Old builds had it on ChatActivity, keep that as fallback.
        val kTarget = Initiator.load("org.telegram.messenger.video.VideoAds")
                ?: Initiator.load("org.telegram.ui.ChatActivity")
                ?: throw ClassNotFoundException("VideoAds/ChatActivity")
        findMethod(kTarget) { name == "logSponsoredClicked" }.hookReturnConstant(null)
    }
}
