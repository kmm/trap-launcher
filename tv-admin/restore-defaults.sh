#!/usr/bin/env bash
# =====================================================================
# TCL Google TV (Android 12) - restore-to-stock script
# Generated from a clean stock snapshot.
# Target: 10.6.23.107:5555
#
# What it does:
#   1. Re-enables EVERY package that was enabled in the stock snapshot
#      (undoes any `pm disable-user` / `pm uninstall --user 0` done during
#       customization, as long as the APK is still on the device).
#   2. Re-applies the stock values for every system/secure/global setting
#      captured in the snapshot.
#
# What it CANNOT undo:
#   - A package you fully removed where the APK no longer exists
#     (system APKs survive `uninstall --user 0`, so `install-existing`
#      brings them back; truly wiped /data apps would need a sideload).
#   - Factory-level stuff outside settings+packages.
#
# Safe to run repeatedly (idempotent).
# =====================================================================
set -u
SERIAL="${1:-10.6.23.107:5555}"
tv() { adb -s "$SERIAL" shell "$@"; }

echo ">> Reconnecting to $SERIAL"
adb connect "${SERIAL}" >/dev/null 2>&1

echo ">> Re-enabling / reinstalling stock packages for user 0"
tv cmd package install-existing android >/dev/null 2>&1
tv pm enable android >/dev/null 2>&1
tv cmd package install-existing android.auto_generated_rro_product__ >/dev/null 2>&1
tv pm enable android.auto_generated_rro_product__ >/dev/null 2>&1
tv cmd package install-existing android.autoinstalls.config.google.gtvpai >/dev/null 2>&1
tv pm enable android.autoinstalls.config.google.gtvpai >/dev/null 2>&1
tv cmd package install-existing com.amazon.amazonvideo.livingroom >/dev/null 2>&1
tv pm enable com.amazon.amazonvideo.livingroom >/dev/null 2>&1
tv cmd package install-existing com.android.backupconfirm >/dev/null 2>&1
tv pm enable com.android.backupconfirm >/dev/null 2>&1
tv cmd package install-existing com.android.bluetooth >/dev/null 2>&1
tv pm enable com.android.bluetooth >/dev/null 2>&1
tv cmd package install-existing com.android.captiveportallogin >/dev/null 2>&1
tv pm enable com.android.captiveportallogin >/dev/null 2>&1
tv cmd package install-existing com.android.certinstaller >/dev/null 2>&1
tv pm enable com.android.certinstaller >/dev/null 2>&1
tv cmd package install-existing com.android.companiondevicemanager >/dev/null 2>&1
tv pm enable com.android.companiondevicemanager >/dev/null 2>&1
tv cmd package install-existing com.android.connectivity.resources >/dev/null 2>&1
tv pm enable com.android.connectivity.resources >/dev/null 2>&1
tv cmd package install-existing com.android.cts.ctsshim >/dev/null 2>&1
tv pm enable com.android.cts.ctsshim >/dev/null 2>&1
tv cmd package install-existing com.android.cts.priv.ctsshim >/dev/null 2>&1
tv pm enable com.android.cts.priv.ctsshim >/dev/null 2>&1
tv cmd package install-existing com.android.dreams.basic >/dev/null 2>&1
tv pm enable com.android.dreams.basic >/dev/null 2>&1
tv cmd package install-existing com.android.dynsystem >/dev/null 2>&1
tv pm enable com.android.dynsystem >/dev/null 2>&1
tv cmd package install-existing com.android.externalstorage >/dev/null 2>&1
tv pm enable com.android.externalstorage >/dev/null 2>&1
tv cmd package install-existing com.android.hotspot2.osulogin >/dev/null 2>&1
tv pm enable com.android.hotspot2.osulogin >/dev/null 2>&1
tv cmd package install-existing com.android.htmlviewer >/dev/null 2>&1
tv pm enable com.android.htmlviewer >/dev/null 2>&1
tv cmd package install-existing com.android.inputdevices >/dev/null 2>&1
tv pm enable com.android.inputdevices >/dev/null 2>&1
tv cmd package install-existing com.android.keychain >/dev/null 2>&1
tv pm enable com.android.keychain >/dev/null 2>&1
tv cmd package install-existing com.android.localtransport >/dev/null 2>&1
tv pm enable com.android.localtransport >/dev/null 2>&1
tv cmd package install-existing com.android.location.fused >/dev/null 2>&1
tv pm enable com.android.location.fused >/dev/null 2>&1
tv cmd package install-existing com.android.managedprovisioning >/dev/null 2>&1
tv pm enable com.android.managedprovisioning >/dev/null 2>&1
tv cmd package install-existing com.android.networkstack.inprocess >/dev/null 2>&1
tv pm enable com.android.networkstack.inprocess >/dev/null 2>&1
tv cmd package install-existing com.android.networkstack.permissionconfig >/dev/null 2>&1
tv pm enable com.android.networkstack.permissionconfig >/dev/null 2>&1
tv cmd package install-existing com.android.networkstack.tethering.inprocess >/dev/null 2>&1
tv pm enable com.android.networkstack.tethering.inprocess >/dev/null 2>&1
tv cmd package install-existing com.android.pacprocessor >/dev/null 2>&1
tv pm enable com.android.pacprocessor >/dev/null 2>&1
tv cmd package install-existing com.android.printspooler >/dev/null 2>&1
tv pm enable com.android.printspooler >/dev/null 2>&1
tv cmd package install-existing com.android.providers.calendar >/dev/null 2>&1
tv pm enable com.android.providers.calendar >/dev/null 2>&1
tv cmd package install-existing com.android.providers.contacts >/dev/null 2>&1
tv pm enable com.android.providers.contacts >/dev/null 2>&1
tv cmd package install-existing com.android.providers.downloads >/dev/null 2>&1
tv pm enable com.android.providers.downloads >/dev/null 2>&1
tv cmd package install-existing com.android.providers.media >/dev/null 2>&1
tv pm enable com.android.providers.media >/dev/null 2>&1
tv cmd package install-existing com.android.providers.media.module >/dev/null 2>&1
tv pm enable com.android.providers.media.module >/dev/null 2>&1
tv cmd package install-existing com.android.providers.settings >/dev/null 2>&1
tv pm enable com.android.providers.settings >/dev/null 2>&1
tv cmd package install-existing com.android.providers.tv >/dev/null 2>&1
tv pm enable com.android.providers.tv >/dev/null 2>&1
tv cmd package install-existing com.android.providers.userdictionary >/dev/null 2>&1
tv pm enable com.android.providers.userdictionary >/dev/null 2>&1
tv cmd package install-existing com.android.proxyhandler >/dev/null 2>&1
tv pm enable com.android.proxyhandler >/dev/null 2>&1
tv cmd package install-existing com.android.se >/dev/null 2>&1
tv pm enable com.android.se >/dev/null 2>&1
tv cmd package install-existing com.android.settings.intelligence >/dev/null 2>&1
tv pm enable com.android.settings.intelligence >/dev/null 2>&1
tv cmd package install-existing com.android.sharedstoragebackup >/dev/null 2>&1
tv pm enable com.android.sharedstoragebackup >/dev/null 2>&1
tv cmd package install-existing com.android.shell >/dev/null 2>&1
tv pm enable com.android.shell >/dev/null 2>&1
tv cmd package install-existing com.android.soundpicker >/dev/null 2>&1
tv pm enable com.android.soundpicker >/dev/null 2>&1
tv cmd package install-existing com.android.statementservice >/dev/null 2>&1
tv pm enable com.android.statementservice >/dev/null 2>&1
tv cmd package install-existing com.android.systemui >/dev/null 2>&1
tv pm enable com.android.systemui >/dev/null 2>&1
tv cmd package install-existing com.android.tethering.overlay >/dev/null 2>&1
tv pm enable com.android.tethering.overlay >/dev/null 2>&1
tv cmd package install-existing com.android.tethering.overlay.gsi >/dev/null 2>&1
tv pm enable com.android.tethering.overlay.gsi >/dev/null 2>&1
tv cmd package install-existing com.android.tv.frameworkpackagestubs >/dev/null 2>&1
tv pm enable com.android.tv.frameworkpackagestubs >/dev/null 2>&1
tv cmd package install-existing com.android.tv.overlay.lowram >/dev/null 2>&1
tv pm enable com.android.tv.overlay.lowram >/dev/null 2>&1
tv cmd package install-existing com.android.tv.overlay.networkstack.inprocess >/dev/null 2>&1
tv pm enable com.android.tv.overlay.networkstack.inprocess >/dev/null 2>&1
tv cmd package install-existing com.android.tv.overlay.settingsprovider >/dev/null 2>&1
tv pm enable com.android.tv.overlay.settingsprovider >/dev/null 2>&1
tv cmd package install-existing com.android.tv.overlay.wifi.resources >/dev/null 2>&1
tv pm enable com.android.tv.overlay.wifi.resources >/dev/null 2>&1
tv cmd package install-existing com.android.tv.settings >/dev/null 2>&1
tv pm enable com.android.tv.settings >/dev/null 2>&1
tv cmd package install-existing com.android.tv.settings.gms.resoverlay >/dev/null 2>&1
tv pm enable com.android.tv.settings.gms.resoverlay >/dev/null 2>&1
tv cmd package install-existing com.android.tv.settings.google.resoverlay >/dev/null 2>&1
tv pm enable com.android.tv.settings.google.resoverlay >/dev/null 2>&1
tv cmd package install-existing com.android.tv.settings.vendor.resoverlay >/dev/null 2>&1
tv pm enable com.android.tv.settings.vendor.resoverlay >/dev/null 2>&1
tv cmd package install-existing com.android.vending >/dev/null 2>&1
tv pm enable com.android.vending >/dev/null 2>&1
tv cmd package install-existing com.android.vpndialogs >/dev/null 2>&1
tv pm enable com.android.vpndialogs >/dev/null 2>&1
tv cmd package install-existing com.android.wallpaper.livepicker >/dev/null 2>&1
tv pm enable com.android.wallpaper.livepicker >/dev/null 2>&1
tv cmd package install-existing com.android.wallpaperbackup >/dev/null 2>&1
tv pm enable com.android.wallpaperbackup >/dev/null 2>&1
tv cmd package install-existing com.android.wifi.resources >/dev/null 2>&1
tv pm enable com.android.wifi.resources >/dev/null 2>&1
tv cmd package install-existing com.google.android.apps.mediashell >/dev/null 2>&1
tv pm enable com.google.android.apps.mediashell >/dev/null 2>&1
tv cmd package install-existing com.google.android.apps.tv.dreamx >/dev/null 2>&1
tv pm enable com.google.android.apps.tv.dreamx >/dev/null 2>&1
tv cmd package install-existing com.google.android.apps.tv.launcherx >/dev/null 2>&1
tv pm enable com.google.android.apps.tv.launcherx >/dev/null 2>&1
tv cmd package install-existing com.google.android.ext.services >/dev/null 2>&1
tv pm enable com.google.android.ext.services >/dev/null 2>&1
tv cmd package install-existing com.google.android.ext.shared >/dev/null 2>&1
tv pm enable com.google.android.ext.shared >/dev/null 2>&1
tv cmd package install-existing com.google.android.feedback >/dev/null 2>&1
tv pm enable com.google.android.feedback >/dev/null 2>&1
tv cmd package install-existing com.google.android.gms >/dev/null 2>&1
tv pm enable com.google.android.gms >/dev/null 2>&1
tv cmd package install-existing com.google.android.gsf >/dev/null 2>&1
tv pm enable com.google.android.gsf >/dev/null 2>&1
tv cmd package install-existing com.google.android.inputmethod.latin >/dev/null 2>&1
tv pm enable com.google.android.inputmethod.latin >/dev/null 2>&1
tv cmd package install-existing com.google.android.katniss >/dev/null 2>&1
tv pm enable com.google.android.katniss >/dev/null 2>&1
tv cmd package install-existing com.google.android.marvin.talkback >/dev/null 2>&1
tv pm enable com.google.android.marvin.talkback >/dev/null 2>&1
tv cmd package install-existing com.google.android.modulemetadata >/dev/null 2>&1
tv pm enable com.google.android.modulemetadata >/dev/null 2>&1
tv cmd package install-existing com.google.android.onetimeinitializer >/dev/null 2>&1
tv pm enable com.google.android.onetimeinitializer >/dev/null 2>&1
tv cmd package install-existing com.google.android.overlay.googlewebview >/dev/null 2>&1
tv pm enable com.google.android.overlay.googlewebview >/dev/null 2>&1
tv cmd package install-existing com.google.android.overlay.gtvsconfigx >/dev/null 2>&1
tv pm enable com.google.android.overlay.gtvsconfigx >/dev/null 2>&1
tv cmd package install-existing com.google.android.overlay.gtvssettingsprovider >/dev/null 2>&1
tv pm enable com.google.android.overlay.gtvssettingsprovider >/dev/null 2>&1
tv cmd package install-existing com.google.android.overlay.modules.ext.services >/dev/null 2>&1
tv pm enable com.google.android.overlay.modules.ext.services >/dev/null 2>&1
tv cmd package install-existing com.google.android.overlay.modules.modulemetadata.forframework >/dev/null 2>&1
tv pm enable com.google.android.overlay.modules.modulemetadata.forframework >/dev/null 2>&1
tv cmd package install-existing com.google.android.overlay.modules.permissioncontroller >/dev/null 2>&1
tv pm enable com.google.android.overlay.modules.permissioncontroller >/dev/null 2>&1
tv cmd package install-existing com.google.android.overlay.modules.permissioncontroller.forframework >/dev/null 2>&1
tv pm enable com.google.android.overlay.modules.permissioncontroller.forframework >/dev/null 2>&1
tv cmd package install-existing com.google.android.packageinstaller >/dev/null 2>&1
tv pm enable com.google.android.packageinstaller >/dev/null 2>&1
tv cmd package install-existing com.google.android.partnersetup >/dev/null 2>&1
tv pm enable com.google.android.partnersetup >/dev/null 2>&1
tv cmd package install-existing com.google.android.permissioncontroller >/dev/null 2>&1
tv pm enable com.google.android.permissioncontroller >/dev/null 2>&1
tv cmd package install-existing com.google.android.play.games >/dev/null 2>&1
tv pm enable com.google.android.play.games >/dev/null 2>&1
tv cmd package install-existing com.google.android.syncadapters.calendar >/dev/null 2>&1
tv pm enable com.google.android.syncadapters.calendar >/dev/null 2>&1
tv cmd package install-existing com.google.android.tts >/dev/null 2>&1
tv pm enable com.google.android.tts >/dev/null 2>&1
tv cmd package install-existing com.google.android.tungsten.setupwraith >/dev/null 2>&1
tv pm enable com.google.android.tungsten.setupwraith >/dev/null 2>&1
tv cmd package install-existing com.google.android.tv.remote.service >/dev/null 2>&1
tv pm enable com.google.android.tv.remote.service >/dev/null 2>&1
tv cmd package install-existing com.google.android.videos >/dev/null 2>&1
tv pm enable com.google.android.videos >/dev/null 2>&1
tv cmd package install-existing com.google.android.webview >/dev/null 2>&1
tv pm enable com.google.android.webview >/dev/null 2>&1
tv cmd package install-existing com.google.android.youtube.tv >/dev/null 2>&1
tv pm enable com.google.android.youtube.tv >/dev/null 2>&1
tv cmd package install-existing com.google.android.youtube.tvmusic >/dev/null 2>&1
tv pm enable com.google.android.youtube.tvmusic >/dev/null 2>&1
tv cmd package install-existing com.netflix.ninja >/dev/null 2>&1
tv pm enable com.netflix.ninja >/dev/null 2>&1
tv cmd package install-existing com.netflix.tokenmanager >/dev/null 2>&1
tv pm enable com.netflix.tokenmanager >/dev/null 2>&1
tv cmd package install-existing com.realtek.airplay2 >/dev/null 2>&1
tv pm enable com.realtek.airplay2 >/dev/null 2>&1
tv cmd package install-existing com.realtek.dongledetect >/dev/null 2>&1
tv pm enable com.realtek.dongledetect >/dev/null 2>&1
tv cmd package install-existing com.realtek.power >/dev/null 2>&1
tv pm enable com.realtek.power >/dev/null 2>&1
tv cmd package install-existing com.realtek.tv.overlay.framework >/dev/null 2>&1
tv pm enable com.realtek.tv.overlay.framework >/dev/null 2>&1
tv cmd package install-existing com.realtek.wifi.resources.overlay >/dev/null 2>&1
tv pm enable com.realtek.wifi.resources.overlay >/dev/null 2>&1
tv cmd package install-existing com.tcl.airplay2 >/dev/null 2>&1
tv pm enable com.tcl.airplay2 >/dev/null 2>&1
tv cmd package install-existing com.tcl.android.webview >/dev/null 2>&1
tv pm enable com.tcl.android.webview >/dev/null 2>&1
tv cmd package install-existing com.tcl.autopair >/dev/null 2>&1
tv pm enable com.tcl.autopair >/dev/null 2>&1
tv cmd package install-existing com.tcl.channelplus >/dev/null 2>&1
tv pm enable com.tcl.channelplus >/dev/null 2>&1
tv cmd package install-existing com.tcl.dashboard >/dev/null 2>&1
tv pm enable com.tcl.dashboard >/dev/null 2>&1
tv cmd package install-existing com.tcl.esticker >/dev/null 2>&1
tv pm enable com.tcl.esticker >/dev/null 2>&1
tv cmd package install-existing com.tcl.exhibit >/dev/null 2>&1
tv pm enable com.tcl.exhibit >/dev/null 2>&1
tv cmd package install-existing com.tcl.factory.view >/dev/null 2>&1
tv pm enable com.tcl.factory.view >/dev/null 2>&1
tv cmd package install-existing com.tcl.gamebar >/dev/null 2>&1
tv pm enable com.tcl.gamebar >/dev/null 2>&1
tv cmd package install-existing com.tcl.globalkeyoverlay >/dev/null 2>&1
tv pm enable com.tcl.globalkeyoverlay >/dev/null 2>&1
tv cmd package install-existing com.tcl.guard >/dev/null 2>&1
tv pm enable com.tcl.guard >/dev/null 2>&1
tv cmd package install-existing com.tcl.hotelmenu >/dev/null 2>&1
tv pm enable com.tcl.hotelmenu >/dev/null 2>&1
tv cmd package install-existing com.tcl.initsetup >/dev/null 2>&1
tv pm enable com.tcl.initsetup >/dev/null 2>&1
tv cmd package install-existing com.tcl.interactive >/dev/null 2>&1
tv pm enable com.tcl.interactive >/dev/null 2>&1
tv cmd package install-existing com.tcl.logkit >/dev/null 2>&1
tv pm enable com.tcl.logkit >/dev/null 2>&1
tv cmd package install-existing com.tcl.messagebox >/dev/null 2>&1
tv pm enable com.tcl.messagebox >/dev/null 2>&1
tv cmd package install-existing com.tcl.ocean.instructions >/dev/null 2>&1
tv pm enable com.tcl.ocean.instructions >/dev/null 2>&1
tv cmd package install-existing com.tcl.partnercustomizer >/dev/null 2>&1
tv pm enable com.tcl.partnercustomizer >/dev/null 2>&1
tv cmd package install-existing com.tcl.providers.config >/dev/null 2>&1
tv pm enable com.tcl.providers.config >/dev/null 2>&1
tv cmd package install-existing com.tcl.repairguide >/dev/null 2>&1
tv pm enable com.tcl.repairguide >/dev/null 2>&1
tv cmd package install-existing com.tcl.smartalexa >/dev/null 2>&1
tv pm enable com.tcl.smartalexa >/dev/null 2>&1
tv cmd package install-existing com.tcl.smartlink.core >/dev/null 2>&1
tv pm enable com.tcl.smartlink.core >/dev/null 2>&1
tv cmd package install-existing com.tcl.suspension >/dev/null 2>&1
tv pm enable com.tcl.suspension >/dev/null 2>&1
tv cmd package install-existing com.tcl.systemserver >/dev/null 2>&1
tv pm enable com.tcl.systemserver >/dev/null 2>&1
tv cmd package install-existing com.tcl.ttvs >/dev/null 2>&1
tv pm enable com.tcl.ttvs >/dev/null 2>&1
tv cmd package install-existing com.tcl.tv >/dev/null 2>&1
tv pm enable com.tcl.tv >/dev/null 2>&1
tv cmd package install-existing com.tcl.tv.plus >/dev/null 2>&1
tv pm enable com.tcl.tv.plus >/dev/null 2>&1
tv cmd package install-existing com.tcl.tv.tclhome_passive >/dev/null 2>&1
tv pm enable com.tcl.tv.tclhome_passive >/dev/null 2>&1
tv cmd package install-existing com.tcl.tvinput >/dev/null 2>&1
tv pm enable com.tcl.tvinput >/dev/null 2>&1
tv cmd package install-existing com.tcl.ui_mediaCenter >/dev/null 2>&1
tv pm enable com.tcl.ui_mediaCenter >/dev/null 2>&1
tv cmd package install-existing com.tcl.UpdatePeripheral >/dev/null 2>&1
tv pm enable com.tcl.UpdatePeripheral >/dev/null 2>&1
tv cmd package install-existing com.tcl.useragreement >/dev/null 2>&1
tv pm enable com.tcl.useragreement >/dev/null 2>&1
tv cmd package install-existing com.tcl.usercenter >/dev/null 2>&1
tv pm enable com.tcl.usercenter >/dev/null 2>&1
tv cmd package install-existing com.tvos >/dev/null 2>&1
tv pm enable com.tvos >/dev/null 2>&1
tv cmd package install-existing tv.samba.ssm.ui >/dev/null 2>&1
tv pm enable tv.samba.ssm.ui >/dev/null 2>&1

echo ">> Restoring settings: system"
tv settings put system accelerometer_rotation '0' >/dev/null 2>&1
tv settings put system alarm_alert_set '1' >/dev/null 2>&1
tv settings put system com.tcl.initSetup.BASICMODEL 'true' >/dev/null 2>&1
tv settings put system dim_screen '1' >/dev/null 2>&1
tv settings put system dtmf_tone '1' >/dev/null 2>&1
tv settings put system dtmf_tone_type '0' >/dev/null 2>&1
tv settings put system end_button_behavior '2' >/dev/null 2>&1
tv settings put system font_scale '1.0' >/dev/null 2>&1
tv settings put system haptic_feedback_enabled '1' >/dev/null 2>&1
tv settings put system hearing_aid '0' >/dev/null 2>&1
tv settings put system lockscreen_sounds_enabled '1' >/dev/null 2>&1
tv settings put system mode_ringer_streams_affected '128' >/dev/null 2>&1
tv settings put system music_max_volume '100' >/dev/null 2>&1
tv settings put system mute_streams_affected '111' >/dev/null 2>&1
tv settings put system notification_light_pulse '1' >/dev/null 2>&1
tv settings put system notification_sound_set '1' >/dev/null 2>&1
tv settings put system pointer_speed '0' >/dev/null 2>&1
tv settings put system recent_play_channel_id '-1' >/dev/null 2>&1
tv settings put system ringtone_set '1' >/dev/null 2>&1
tv settings put system screen_brightness '102' >/dev/null 2>&1
tv settings put system screen_brightness_for_vr '86' >/dev/null 2>&1
tv settings put system screen_brightness_mode '0' >/dev/null 2>&1
tv settings put system screen_off_timeout '600000' >/dev/null 2>&1
tv settings put system sensitive_indicator_switch '-1' >/dev/null 2>&1
tv settings put system sound_effect_gamemaster_sound_mode '1' >/dev/null 2>&1
tv settings put system sound_effects_enabled '0' >/dev/null 2>&1
tv settings put system sys.livetv.act_state '0' >/dev/null 2>&1
tv settings put system sys.livetv.info_state '0' >/dev/null 2>&1
tv settings put system system_locales 'en-US' >/dev/null 2>&1
tv settings put system tcl_app_autoupdate '1' >/dev/null 2>&1
tv settings put system tcl_app_eva_support_float_gesture 'false' >/dev/null 2>&1
tv settings put system tcl_app_factory_dvb_t2_support 'ON' >/dev/null 2>&1
tv settings put system tcl_app_factory_poweron_shop_status 'standby' >/dev/null 2>&1
tv settings put system tcl_app_factory_pvr_support 'ON' >/dev/null 2>&1
tv settings put system tcl_app_factory_shop_clean_list 'com.netflix.ninja,com.android.providers.settings,com.google.android.tungsten.setupwraith,com.tcl.smartalexa,com.google.android.tvlauncher,com.google.android.apps.tv.launcherx,com.tcl.usercenter,com.tcl.dashboard' >/dev/null 2>&1
tv settings put system tcl_app_hotel_mode_define_app 'null' >/dev/null 2>&1
tv settings put system tcl_app_hotel_picture_mode_preset_smart_q 'SmartHDR' >/dev/null 2>&1
tv settings put system tcl_app_hotel_picture_mode_preset_stadium 'Sport' >/dev/null 2>&1
tv settings put system tcl_app_hotel_picture_mode_preset_standard 'Standard' >/dev/null 2>&1
tv settings put system tcl_app_hotel_picture_mode_preset_studio 'Movie' >/dev/null 2>&1
tv settings put system tcl_app_hotel_picture_mode_preset_vivid 'Vivid' >/dev/null 2>&1
tv settings put system tcl_app_hotel_sound_mode_preset_dynamic 'Intelligent' >/dev/null 2>&1
tv settings put system tcl_app_hotel_sound_mode_preset_game 'Game' >/dev/null 2>&1
tv settings put system tcl_app_hotel_sound_mode_preset_movie 'Movie' >/dev/null 2>&1
tv settings put system tcl_app_hotel_sound_mode_preset_music 'Music' >/dev/null 2>&1
tv settings put system tcl_app_hotel_sound_mode_preset_new 'Voice' >/dev/null 2>&1
tv settings put system tcl_app_hotel_sound_mode_preset_sport 'Sport' >/dev/null 2>&1
tv settings put system tcl_app_hotel_sound_mode_preset_stadium 'Stadium' >/dev/null 2>&1
tv settings put system tcl_app_hotel_sound_mode_preset_standard 'Standard' >/dev/null 2>&1
tv settings put system tcl_app_hotel_sound_mode_preset_user 'Personal' >/dev/null 2>&1
tv settings put system tcl_app_initsetup_enable_country_region 'true' >/dev/null 2>&1
tv settings put system tcl_app_initsetup_freeviewplay 'false' >/dev/null 2>&1
tv settings put system tcl_app_initsetup_support_bt_remote 'true' >/dev/null 2>&1
tv settings put system tcl_app_livetv_cert_tivu 'false' >/dev/null 2>&1
tv settings put system tcl_app_livetv_epg_timeoffset 'false' >/dev/null 2>&1
tv settings put system tcl_app_livetv_hide_atmos_logo 'false' >/dev/null 2>&1
tv settings put system tcl_app_livetv_inner_soundbar 'false' >/dev/null 2>&1
tv settings put system tcl_app_livetv_tv_share_list 'YES' >/dev/null 2>&1
tv settings put system tcl_app_power_off_time_delay '-1' >/dev/null 2>&1
tv settings put system tcl_app_power_off_time_expire '0' >/dev/null 2>&1
tv settings put system tcl_app_settings_120_dlg_new 'true' >/dev/null 2>&1
tv settings put system tcl_app_settings_audio_description_adjust_alone 'true' >/dev/null 2>&1
tv settings put system tcl_app_settings_audio_description_controller 'false' >/dev/null 2>&1
tv settings put system tcl_app_settings_audio_output_headphone_speaker 'true' >/dev/null 2>&1
tv settings put system tcl_app_settings_autoshopmode_enabled '1' >/dev/null 2>&1
tv settings put system tcl_app_settings_blue_light 'true' >/dev/null 2>&1
tv settings put system tcl_app_settings_children_lock 'true' >/dev/null 2>&1
tv settings put system tcl_app_settings_disable_adaptive_volume 'false' >/dev/null 2>&1
tv settings put system tcl_app_settings_disable_dts 'false' >/dev/null 2>&1
tv settings put system tcl_app_settings_disable_hearing 'false' >/dev/null 2>&1
tv settings put system tcl_app_settings_disable_quicksettings 'false' >/dev/null 2>&1
tv settings put system tcl_app_settings_dynamic_rgb_enhance 'false' >/dev/null 2>&1
tv settings put system tcl_app_settings_eARC_mode 'true' >/dev/null 2>&1
tv settings put system tcl_app_settings_eisa 'false' >/dev/null 2>&1
tv settings put system tcl_app_settings_enable_sports_mode 'true' >/dev/null 2>&1
tv settings put system tcl_app_settings_game_master 'false' >/dev/null 2>&1
tv settings put system tcl_app_settings_game_master_version 'GameMaster20' >/dev/null 2>&1
tv settings put system tcl_app_settings_hbbtv 'true' >/dev/null 2>&1
tv settings put system tcl_app_settings_japan_self_bml 'false' >/dev/null 2>&1
tv settings put system tcl_app_settings_led_motion_clarity 'false' >/dev/null 2>&1
tv settings put system tcl_app_settings_multi_sound_device 'true' >/dev/null 2>&1
tv settings put system tcl_app_settings_netflix_property '/tclconfig/software/param/apps/nrdp_rtk.json' >/dev/null 2>&1
tv settings put system tcl_app_settings_network_standby 'true' >/dev/null 2>&1
tv settings put system tcl_app_settings_output_device 'false' >/dev/null 2>&1
tv settings put system tcl_app_settings_picture_dynamic_contrast_version1 'false' >/dev/null 2>&1
tv settings put system tcl_app_settings_picture_preset_hdr 'HDR10_BRIGHT,HDR10_SOFT,HDR10_ECO,HDR10_USER' >/dev/null 2>&1
tv settings put system tcl_app_settings_report_controller 'false' >/dev/null 2>&1
tv settings put system tcl_app_settings_seven_equalizer 'false' >/dev/null 2>&1
tv settings put system tcl_app_settings_sound_processing 'true' >/dev/null 2>&1
tv settings put system tcl_app_settings_standby_version '2' >/dev/null 2>&1
tv settings put system tcl_app_settings_support_airplay 'true' >/dev/null 2>&1
tv settings put system tcl_app_settings_support_imax 'false' >/dev/null 2>&1
tv settings put system tcl_app_settings_support_s3 ' ' >/dev/null 2>&1
tv settings put system tcl_app_settings_truecut_controller 'false' >/dev/null 2>&1
tv settings put system tcl_app_settings_ziggo 'false' >/dev/null 2>&1
tv settings put system tcl_app_submenu_keycode '-1' >/dev/null 2>&1
tv settings put system tcl_audio_sbar_combo_volume_init '1' >/dev/null 2>&1
tv settings put system tcl_sys_audio_ad_volume '50' >/dev/null 2>&1
tv settings put system tcl_sys_audio_adescription_volume '50' >/dev/null 2>&1
tv settings put system tcl_sys_audio_aiaq_adaptive_content '0' >/dev/null 2>&1
tv settings put system tcl_sys_audio_atmos '1' >/dev/null 2>&1
tv settings put system tcl_sys_audio_balance '0' >/dev/null 2>&1
tv settings put system tcl_sys_audio_decoder_type_128 '0' >/dev/null 2>&1
tv settings put system tcl_sys_audio_decoder_type_2 '0' >/dev/null 2>&1
tv settings put system tcl_sys_audio_decoder_type_8 '0' >/dev/null 2>&1
tv settings put system tcl_sys_audio_dolby_dts_type '1' >/dev/null 2>&1
tv settings put system tcl_sys_audio_eq_band_0 '0' >/dev/null 2>&1
tv settings put system tcl_sys_audio_eq_band_1 '0' >/dev/null 2>&1
tv settings put system tcl_sys_audio_eq_band_2 '0' >/dev/null 2>&1
tv settings put system tcl_sys_audio_eq_band_3 '0' >/dev/null 2>&1
tv settings put system tcl_sys_audio_eq_band_4 '0' >/dev/null 2>&1
tv settings put system tcl_sys_audio_gamemaster_sound_mode '4' >/dev/null 2>&1
tv settings put system tcl_sys_audio_hearing_aid '0' >/dev/null 2>&1
tv settings put system tcl_sys_audio_inputlevel '0' >/dev/null 2>&1
tv settings put system tcl_sys_audio_night_mode '0' >/dev/null 2>&1
tv settings put system tcl_sys_audio_sound_filed_adaption '-1' >/dev/null 2>&1
tv settings put system tcl_sys_audio_sound_mode '0' >/dev/null 2>&1
tv settings put system tcl_sys_audio_sound_scene '0' >/dev/null 2>&1
tv settings put system tcl_sys_audio_spdif_delay '0' >/dev/null 2>&1
tv settings put system tcl_sys_audio_spdif_outmode '1' >/dev/null 2>&1
tv settings put system tcl_sys_audio_spdifmode_bt_a2dp '1' >/dev/null 2>&1
tv settings put system tcl_sys_audio_spdifmode_headphone '1' >/dev/null 2>&1
tv settings put system tcl_sys_audio_spdifmode_hmdi_arc '3' >/dev/null 2>&1
tv settings put system tcl_sys_audio_spdifmode_hmdi_earc '3' >/dev/null 2>&1
tv settings put system tcl_sys_audio_spdifmode_line '3' >/dev/null 2>&1
tv settings put system tcl_sys_audio_spdifmode_spdif '3' >/dev/null 2>&1
tv settings put system tcl_sys_audio_spdifmode_speaker '1' >/dev/null 2>&1
tv settings put system tcl_sys_audio_spdifmode_speaker_a2dp '1' >/dev/null 2>&1
tv settings put system tcl_sys_audio_spdifmode_speaker_arc '4' >/dev/null 2>&1
tv settings put system tcl_sys_audio_spdifmode_speaker_headphone '1' >/dev/null 2>&1
tv settings put system tcl_sys_audio_system_option_type_8195 '0' >/dev/null 2>&1
tv settings put system tcl_sys_audio_upgrade_vsf_decoupling '1' >/dev/null 2>&1
tv settings put system tcl_sys_audio_vertical_sound_field '0' >/dev/null 2>&1
tv settings put system tcl_sys_autoshop_auto_standby_counts '3' >/dev/null 2>&1
tv settings put system tcl_sys_autoshop_no_operation_counts '3' >/dev/null 2>&1
tv settings put system tcl_sys_autoshop_no_operation_period '21600000' >/dev/null 2>&1
tv settings put system tcl_sys_country_code 'US' >/dev/null 2>&1
tv settings put system tcl_sys_country_defaultcode 'US' >/dev/null 2>&1
tv settings put system tcl_sys_hardware_menuhelp_keyreverse 'false' >/dev/null 2>&1
tv settings put system tcl_sys_hardware_menuhelp_type 'keyboard:1' >/dev/null 2>&1
tv settings put system tcl_sys_input_intercept_power '' >/dev/null 2>&1
tv settings put system tcl_sys_input_rc_pair_showing '0' >/dev/null 2>&1
tv settings put system tcl_sys_input_teletext_interceptkey 'false' >/dev/null 2>&1
tv settings put system tcl_sys_lights_farfiled_voice_led_enabled '1' >/dev/null 2>&1
tv settings put system tcl_sys_lights_led_indicator_booting '0' >/dev/null 2>&1
tv settings put system tcl_sys_lights_led_indicator_standby '1' >/dev/null 2>&1
tv settings put system tcl_sys_lights_led_indicator_standbying '0' >/dev/null 2>&1
tv settings put system tcl_sys_lights_led_indicator_working '0' >/dev/null 2>&1
tv settings put system tcl_sys_network_standby_enabled '0' >/dev/null 2>&1
tv settings put system tcl_sys_pms_str_enabled '1' >/dev/null 2>&1
tv settings put system tcl_sys_region_AustraliaRegion '0' >/dev/null 2>&1
tv settings put system tcl_sys_region_SpainRegion '0' >/dev/null 2>&1
tv settings put system tcl_sys_settings_provider_version '2.0008' >/dev/null 2>&1
tv settings put system tcl_sys_sound_effects_type '0' >/dev/null 2>&1
tv settings put system tcl_sys_speaker_wifi_audio_sound_mode '0' >/dev/null 2>&1
tv settings put system tcl_sys_support_new_menu_keycode 'true' >/dev/null 2>&1
tv settings put system tcl_sys_tmms_auth_mode 'ciplus_upgrade_end' >/dev/null 2>&1
tv settings put system tcl_sys_tmms_emergency_mode 'eas_off' >/dev/null 2>&1
tv settings put system tcl_sys_tmms_location_mode 'home' >/dev/null 2>&1
tv settings put system tcl_sys_tmms_search_mode 'search_tv_end' >/dev/null 2>&1
tv settings put system time_12_24 '12' >/dev/null 2>&1
tv settings put system tty_mode '0' >/dev/null 2>&1
tv settings put system user_rotation '0' >/dev/null 2>&1
tv settings put system vibrate_when_ringing '0' >/dev/null 2>&1
tv settings put system volume_alarm '6' >/dev/null 2>&1
tv settings put system volume_bluetooth_sco '7' >/dev/null 2>&1
tv settings put system volume_music '5' >/dev/null 2>&1
tv settings put system volume_music_speaker '24' >/dev/null 2>&1
tv settings put system volume_notification '5' >/dev/null 2>&1
tv settings put system volume_ring '5' >/dev/null 2>&1
tv settings put system volume_system '7' >/dev/null 2>&1
tv settings put system volume_voice '4' >/dev/null 2>&1

echo ">> Restoring settings: secure"
tv settings put secure accessibility_button_mode '1' >/dev/null 2>&1
tv settings put secure accessibility_display_inversion_enabled 'null' >/dev/null 2>&1
tv settings put secure accessibility_display_magnification_enabled '0' >/dev/null 2>&1
tv settings put secure accessibility_display_magnification_scale '2.0' >/dev/null 2>&1
tv settings put secure accessibility_enabled '0' >/dev/null 2>&1
tv settings put secure accessibility_magnification_capability '3' >/dev/null 2>&1
tv settings put secure adaptive_sleep 'null' >/dev/null 2>&1
tv settings put secure allowed_geolocation_origins 'http://www.google.com http://www.google.co.uk' >/dev/null 2>&1
tv settings put secure android_id '6a749dd3cb76f1c7' >/dev/null 2>&1
tv settings put secure assistant 'com.google.android.katniss/.search.serviceapi.KatnissVoiceInteractionService' >/dev/null 2>&1
tv settings put secure attentive_timeout '-1' >/dev/null 2>&1
tv settings put secure autofill_field_classification '1' >/dev/null 2>&1
tv settings put secure autofill_service 'com.google.android.gms/.autofill.service.AutofillService' >/dev/null 2>&1
tv settings put secure autofill_service_search_uri 'https://play.google.com/store/apps/collection/promotion_30029f7_autofillservices_apps' >/dev/null 2>&1
tv settings put secure autofill_user_data_max_category_count '20' >/dev/null 2>&1
tv settings put secure aware_enabled '0' >/dev/null 2>&1
tv settings put secure aware_lock_enabled '0' >/dev/null 2>&1
tv settings put secure backup_enabled '0' >/dev/null 2>&1
tv settings put secure backup_transport 'com.google.android.gms/.backup.BackupTransportService' >/dev/null 2>&1
tv settings put secure bluetooth_address '38:9B:73:E1:2E:2A' >/dev/null 2>&1
tv settings put secure bluetooth_name 'GoogleTV5869' >/dev/null 2>&1
tv settings put secure charging_sounds_enabled '1' >/dev/null 2>&1
tv settings put secure charging_vibration_enabled '1' >/dev/null 2>&1
tv settings put secure config_update_certificate 'MIID4TCCAsmgAwIBAgIJAMsyDT+FwMuvMA0GCSqGSIb3DQEBBQUAMIGGMQswCQYDVQQGEwJVUzETMBEGA1UECAwKQ2FsaWZvcm5pYTEWMBQGA1UEBwwNTW91bnRhaW4gVmlldzETMBEGA1UECgwKR29vZ2xlIEluYzEQMA4GA1UECwwHQW5kcm9pZDEjMCEGCSqGSIb3DQEJARYUc2VjdXJpdHlAYW5kcm9pZC5jb20wHhcNMTIwOTEwMjA0NDQxWhcNMTIxMDEwMjA0NDQxWjCBhjELMAkGA1UEBhMCVVMxEzARBgNVBAgMCkNhbGlmb3JuaWExFjAUBgNVBAcMDU1vdW50YWluIFZpZXcxEzARBgNVBAoMCkdvb2dsZSBJbmMxEDAOBgNVBAsMB0FuZHJvaWQxIzAhBgkqhkiG9w0BCQEWFHNlY3VyaXR5QGFuZHJvaWQuY29tMIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAwuFNNPal1QpUSH8MU5T+BSSbCv/jTU8pbRKwYfq4ZmsjG1BxX8GJS/itdHr5IgG5YGSRpB9JkWJTAne54Qv2xX3ck8yMySjOKbsCuF3Qnrv1HiM1w0PmMvPC5GvDJz9alrrsq6uj40Hd5ina8pTKieYO1PNIf1MByBnrq/615cPOwb4UAYUwx4ChFG8aUNoChgYk0Ain7YoX4Pw7/tXIiVArsPWRbtzXVaMNWONRUM3SGVT5NO67LEEk0vIkDVjmGnJaDkkF+yqAr24ekl2qdMQb9cEnc1wNCMtVdyxUelZoVxFnot3m4ZhYIPzGI2E88TJ6c30Qs1ocHuPXW8KfGQIDAQABo1AwTjAdBgNVHQ4EFgQUXlT7Zj4V/hHVbyL54kmRYizK/powHwYDVR0jBBgwFoAUXlT7Zj4V/hHVbyL54kmRYizK/powDAYDVR0TBAUwAwEB/zANBgkqhkiG9w0BAQUFAAOCAQEAE5D6pMFMJMwVTtrzZXExgn6r2q7LugmdIpaoFjiU/Iv/bk3VvhDU5jjE54G/fqi/g415yowkFQ02/ZkrTm/q3anvWsppN3NEns2YDi4moEhwLZcCVBzhjkppHGgkLHadzlJZdUFLnzZbDuiZrDNPEkjldVejF1qGt6LbW6d8xNmscerUdKJSUqryOi3U8SXjlTWu5d/hmajQLEe7VJ3y8q5rEsCfsb15EyYxNLfTZuf4PXVU/+kSciTyJxkPZAaz2J1zXQegzC+k3gzNnovlHYlDc5EaVnprsBgOCkaWQfjr6/5YyJysM96WMjndIjyFZSHnj9yF4j7JDwB9qEfxvA==' >/dev/null 2>&1
tv settings put secure default_input_method 'com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME' >/dev/null 2>&1
tv settings put secure default_voice_input_method 'com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService' >/dev/null 2>&1
tv settings put secure double_tap_to_wake '1' >/dev/null 2>&1
tv settings put secure dropbox:data_app_anr 'disabled' >/dev/null 2>&1
tv settings put secure dropbox:data_app_crash 'disabled' >/dev/null 2>&1
tv settings put secure dropbox:data_app_wtf 'disabled' >/dev/null 2>&1
tv settings put secure enabled_accessibility_services '' >/dev/null 2>&1
tv settings put secure enabled_input_methods 'com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME:com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService' >/dev/null 2>&1
tv settings put secure enabled_notification_listeners 'com.google.android.apps.tv.launcherx/com.google.android.apps.tv.launcherx.coreservices.notificationlistener.TvNotificationListenerService' >/dev/null 2>&1
tv settings put secure facelock_detection_threshold '0.0' >/dev/null 2>&1
tv settings put secure facelock_liveliness_recognition_threshold '2.2' >/dev/null 2>&1
tv settings put secure facelock_max_center_movement '10.0' >/dev/null 2>&1
tv settings put secure hush_gesture_used '0' >/dev/null 2>&1
tv settings put secure immersive_mode_confirmations '' >/dev/null 2>&1
tv settings put secure input_methods_subtype_history 'com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME;-921088104' >/dev/null 2>&1
tv settings put secure install_non_market_apps '1' >/dev/null 2>&1
tv settings put secure last_setup_shown '0' >/dev/null 2>&1
tv settings put secure location_mode '3' >/dev/null 2>&1
tv settings put secure lock_screen_allow_private_notifications '1' >/dev/null 2>&1
tv settings put secure lock_screen_owner_info_enabled '0' >/dev/null 2>&1
tv settings put secure lock_screen_show_notifications '1' >/dev/null 2>&1
tv settings put secure lockscreen.disabled '1' >/dev/null 2>&1
tv settings put secure lockscreen.options 'enable_facelock' >/dev/null 2>&1
tv settings put secure lockscreen_show_controls '1' >/dev/null 2>&1
tv settings put secure lockscreen_show_wallet '1' >/dev/null 2>&1
tv settings put secure long_press_timeout '400' >/dev/null 2>&1
tv settings put secure maintenance_window '0400-0600' >/dev/null 2>&1
tv settings put secure manual_ringer_toggle_count '0' >/dev/null 2>&1
tv settings put secure masterLocationPackagePrefixBlacklist 'com.google.,com.semaphoremobile.zagat.android' >/dev/null 2>&1
tv settings put secure masterLocationPackagePrefixWhitelist 'com.google.android.gms' >/dev/null 2>&1
tv settings put secure media_button_receiver '' >/dev/null 2>&1
tv settings put secure mock_location '0' >/dev/null 2>&1
tv settings put secure mount_play_not_snd '1' >/dev/null 2>&1
tv settings put secure mount_ums_autostart '0' >/dev/null 2>&1
tv settings put secure mount_ums_notify_enabled '1' >/dev/null 2>&1
tv settings put secure mount_ums_prompt '1' >/dev/null 2>&1
tv settings put secure multi_press_timeout '300' >/dev/null 2>&1
tv settings put secure nas_settings_updated '1' >/dev/null 2>&1
tv settings put secure navigation_mode '0' >/dev/null 2>&1
tv settings put secure nearby_sharing_component 'com.google.android.gms/com.google.android.gms.nearby.sharing.main.MainActivity' >/dev/null 2>&1
tv settings put secure notification_badging '1' >/dev/null 2>&1
tv settings put secure notification_bubbles '1' >/dev/null 2>&1
tv settings put secure one_handed_mode_activated '0' >/dev/null 2>&1
tv settings put secure one_handed_mode_enabled '0' >/dev/null 2>&1
tv settings put secure pai_selection_page_complete '0' >/dev/null 2>&1
tv settings put secure power_menu_locked_show_content '1' >/dev/null 2>&1
tv settings put secure print_service_search_uri 'https://play.google.com/store/apps/collection/promotion_3000abc_print_services' >/dev/null 2>&1
tv settings put secure pubkey_blacklist '410f36363258f30b347d12ce4863e433437806a8,c4f9663716cd5e71d6950b5f33ce041c95b435d1,e23b8d105f87710a68d9248050ebefc627be4ca6,7b2e16bc39bcd72b456e9f055d1de615b74945db,e8f91200c65cee16e039b9f883841661635f81c5,0129bcd5b448ae8d2496d1c3e19723919088e152,d33c5b41e45cc4b3be9ad6952c4ecc2528032981,e12d89f56d2276f830e6ceafa66c725c0b41a932,d9f5c6ce57ffaa39cc7ed172bd53e0d307834bd1,3ecf4bbbe46096d514bb539bb913d77aa4ef31bf,685eec0a39f668ae8fd8964f987476b4504fd2be,0e502d4dd1e160368a31f06a810431ba6f72c041,93d1532229cc2abd21dff597ee320fe4246f3d0c,f57179faea10c5438cb0c6e1cc277b6e0db2ff54,077ac7de8da558643a06c5369e554faeb3dfa166,e58e315baaeeaac6e72ec9573670ca2f254ec347,384d0c1dc477a7b3f86786d018519f589f1e9e25,c1f9f2894f2e8521507c089f362d5cd9feff7e21,11f75f354126c2c849f53f29cf929604233cf869,e0e90e95afab970b897bfb503f72cb4c06cfb4f3,7923d58d0fe03ce6abadae271a6d94f414d1a873,63eeebbaed8e3592d2c87d40eb320edf75ea6494,c680d2f20aa19fc39379296fa5010dc39f8d0709,b1a1d1dd01491b94c2a71e60033f6d5fe9d72fdf,3145de03c55164ac86342b924f45862b5f645969,ea337b1e0176d3e21e1296fb988239371312536b,61d55d09fba074c672c09461b89dddd079ee4abf,385698c49f182af28d29231fabb11f76bf32675c,21ba2f50e6811f19f00918e31e449c50683bee2e' >/dev/null 2>&1
tv settings put secure screensaver_activate_on_dock '1' >/dev/null 2>&1
tv settings put secure screensaver_activate_on_sleep '1' >/dev/null 2>&1
tv settings put secure screensaver_components 'com.google.android.apps.tv.dreamx/.service.Backdrop' >/dev/null 2>&1
tv settings put secure screensaver_default_component 'com.google.android.apps.tv.dreamx/.service.Backdrop' >/dev/null 2>&1
tv settings put secure screensaver_enabled '1' >/dev/null 2>&1
tv settings put secure selected_input_method_subtype '-1' >/dev/null 2>&1
tv settings put secure selected_spell_checker '' >/dev/null 2>&1
tv settings put secure selected_spell_checker_subtype '0' >/dev/null 2>&1
tv settings put secure send_action_app_error '1' >/dev/null 2>&1
tv settings put secure serial_blacklist '' >/dev/null 2>&1
tv settings put secure shop_reset '1' >/dev/null 2>&1
tv settings put secure show_ime_with_hard_keyboard '1' >/dev/null 2>&1
tv settings put secure show_zen_settings_suggestion '1' >/dev/null 2>&1
tv settings put secure silence_gesture '0' >/dev/null 2>&1
tv settings put secure skip_gesture '0' >/dev/null 2>&1
tv settings put secure sleep_timeout '1139000' >/dev/null 2>&1
tv settings put secure snoozed_schedule_condition_provider '' >/dev/null 2>&1
tv settings put secure speak_password '1' >/dev/null 2>&1
tv settings put secure ssl_session_cache 'file' >/dev/null 2>&1
tv settings put secure swipe_bottom_to_notification_enabled '0' >/dev/null 2>&1
tv settings put secure sync_parent_sounds '1' >/dev/null 2>&1
tv settings put secure sysui_do_not_disturb 'null' >/dev/null 2>&1
tv settings put secure sysui_tuner_version '4' >/dev/null 2>&1
tv settings put secure sysui_volume_down_silent 'null' >/dev/null 2>&1
tv settings put secure sysui_volume_up_silent 'null' >/dev/null 2>&1
tv settings put secure tcl_app_livetv_audio_descriptor_switch '0' >/dev/null 2>&1
tv settings put secure tcl_app_livetv_audio_ei_preferred_language 'eng' >/dev/null 2>&1
tv settings put secure tcl_app_livetv_audio_preferred_language 'eng' >/dev/null 2>&1
tv settings put secure tcl_app_livetv_audio_second_preferred_language 'spa' >/dev/null 2>&1
tv settings put secure tcl_app_livetv_closed_caption_analog_type '1' >/dev/null 2>&1
tv settings put secure tcl_app_livetv_closed_caption_digital_type '1' >/dev/null 2>&1
tv settings put secure tcl_app_livetv_subtitle_preferred_language 'eng' >/dev/null 2>&1
tv settings put secure tcl_app_livetv_subtitle_second_preferred_language 'spa' >/dev/null 2>&1
tv settings put secure tcl_app_livetv_subtitle_switch '0' >/dev/null 2>&1
tv settings put secure tcl_app_livetv_teletext_decoding_page_language '0' >/dev/null 2>&1
tv settings put secure tcl_app_livetv_teletext_language 'eng' >/dev/null 2>&1
tv settings put secure tcl_app_livetv_timeshift_switch '1' >/dev/null 2>&1
tv settings put secure tcl_app_setting_audio_delay '0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;' >/dev/null 2>&1
tv settings put secure tcl_sys_hdmi_144vrr_config_hdmi1 '0' >/dev/null 2>&1
tv settings put secure tcl_sys_hdmi_144vrr_config_hdmi2 '0' >/dev/null 2>&1
tv settings put secure tcl_sys_hdmi_144vrr_config_hdmi3 '0' >/dev/null 2>&1
tv settings put secure tcl_sys_hdmi_144vrr_config_hdmi4 '0' >/dev/null 2>&1
tv settings put secure tcl_sys_hdmi_edid_version_hdmi1 '0' >/dev/null 2>&1
tv settings put secure tcl_sys_hdmi_edid_version_hdmi2 '0' >/dev/null 2>&1
tv settings put secure tcl_sys_hdmi_edid_version_hdmi3 '0' >/dev/null 2>&1
tv settings put secure tcl_sys_hdmi_edid_version_hdmi4 '0' >/dev/null 2>&1
tv settings put secure tcl_sys_settings_provider_version '2.0008' >/dev/null 2>&1
tv settings put secure tcl_sys_tv_input_current_device_id '21' >/dev/null 2>&1
tv settings put secure tcl_sys_tv_input_last_device_id '2' >/dev/null 2>&1
tv settings put secure touch_exploration_enabled '0' >/dev/null 2>&1
tv settings put secure trust_agents_initialized '1' >/dev/null 2>&1
tv settings put secure tv_user_setup_complete '1' >/dev/null 2>&1
tv settings put secure unknown_sources_default_reversed '1' >/dev/null 2>&1
tv settings put secure user_setup_complete '1' >/dev/null 2>&1
tv settings put secure voice_interaction_service 'com.google.android.katniss/.search.serviceapi.KatnissVoiceInteractionService' >/dev/null 2>&1
tv settings put secure voice_recognition_service 'com.google.android.tts/com.google.android.apps.speech.tts.googletts.service.GoogleTTSRecognitionService' >/dev/null 2>&1
tv settings put secure volume_hush_gesture '1' >/dev/null 2>&1
tv settings put secure wake_gesture_enabled '1' >/dev/null 2>&1
tv settings put secure zen_duration '0' >/dev/null 2>&1
tv settings put secure zen_settings_suggestion_viewed '0' >/dev/null 2>&1
tv settings put secure zen_settings_updated '1' >/dev/null 2>&1

echo ">> Restoring settings: global"
tv settings put global DEVICE_ACTIVED_TIME '2026-11-01 04:14:06' >/dev/null 2>&1
tv settings put global ENTER_FAC_FLAG '0' >/dev/null 2>&1
tv settings put global InterceptApp '' >/dev/null 2>&1
tv settings put global Phenotype_boot_count '3' >/dev/null 2>&1
tv settings put global Phenotype_flags 'activity_starts_logging_enabled:alarm_manager_constants:alarm_manager_dummy_flags:always_on_display_constants:anomaly_config:anomaly_config_version:anomaly_detection_constants:app_idle_constants:app_standby_enabled:backup_agent_timeout_parameters:battery_stats_constants:battery_tip_constants:binder_calls_stats:ble_scan_balanced_interval_ms:ble_scan_balanced_window_ms:ble_scan_low_power_interval_ms:ble_scan_low_power_window_ms:blocking_helper_dismiss_to_view_ratio:blocking_helper_streak_limit:emergency_call_codes_data:gnss_satellite_blocklist:hybrid_sysui_battery_warning_flags:job_scheduler_constants:job_scheduler_quota_controller_constants:job_scheduler_time_controller_constants:location_background_throttle_interval_ms:location_ignore_settings_package_whitelist:network_watchlist_enabled:night_display_forced_auto_mode_available:notification_snooze_options:phenotype_test_setting:settings_use_external_provider_api:settings_use_psd_api:smart_replies_in_notifications_flags:sqlite_compatibility_wal_flags:sys_uidcpupower:text_classifier_constants:zram_enabled' >/dev/null 2>&1
tv settings put global THE_FIRST_NET_CONNECTED 'true' >/dev/null 2>&1
tv settings put global _boot_Phenotype_flags '' >/dev/null 2>&1
tv settings put global activity_starts_logging_enabled '1' >/dev/null 2>&1
tv settings put global adb_enabled '1' >/dev/null 2>&1
tv settings put global adb_wifi_enabled '0' >/dev/null 2>&1
tv settings put global add_users_when_locked '0' >/dev/null 2>&1
tv settings put global airplane_mode_on '0' >/dev/null 2>&1
tv settings put global airplane_mode_radios 'cell,bluetooth,wifi,nfc,wimax' >/dev/null 2>&1
tv settings put global airplane_mode_toggleable_radios 'bluetooth,wifi,nfc' >/dev/null 2>&1
tv settings put global alarm_manager_constants '' >/dev/null 2>&1
tv settings put global alarm_manager_dummy_flags 'null' >/dev/null 2>&1
tv settings put global always_on_display_constants 'null' >/dev/null 2>&1
tv settings put global anomaly_config '' >/dev/null 2>&1
tv settings put global anomaly_config_version '11' >/dev/null 2>&1
tv settings put global anomaly_detection_constants 'null' >/dev/null 2>&1
tv settings put global app_idle_constants '' >/dev/null 2>&1
tv settings put global app_standby_enabled '1' >/dev/null 2>&1
tv settings put global apply_ramping_ringer '0' >/dev/null 2>&1
tv settings put global assisted_gps_enabled '1' >/dev/null 2>&1
tv settings put global audio_safe_volume_state '3' >/dev/null 2>&1
tv settings put global auto_time '1' >/dev/null 2>&1
tv settings put global auto_time_zone '1' >/dev/null 2>&1
tv settings put global autofill_compat_mode_allowed_packages 'com.brave.browser[url_bar]:com.brave.browser_beta[url_bar]:com.brave.browser_nightly[url_bar]:com.microsoft.emmx[url_bar]:com.microsoft.emmx.beta[url_bar]:com.microsoft.emmx.canary[url_bar]:com.microsoft.emmx.dev[url_bar]:com.opera.browser[url_field]:com.opera.browser.beta[url_bar]:com.opera.mini.native[url_bar]:com.opera.mini.native.beta[url_bar]:com.sec.android.app.sbrowser[location_bar_edit_text]:com.sec.android.app.sbrowser.beta[location_bar_edit_text]:org.mozilla.fennec_aurora[url_bar]:org.mozilla.firefox[url_bar]:org.mozilla.firefox_beta[url_bar]' >/dev/null 2>&1
tv settings put global average_time_to_discharge '-1' >/dev/null 2>&1
tv settings put global avr_capability_ddp_atmos '0' >/dev/null 2>&1
tv settings put global backup_agent_timeout_parameters '' >/dev/null 2>&1
tv settings put global battery_estimates_last_update_time '1793557504890' >/dev/null 2>&1
tv settings put global battery_stats_constants 'track_cpu_times_by_proc_state=false' >/dev/null 2>&1
tv settings put global battery_tip_constants 'app_restriction_enabled=true' >/dev/null 2>&1
tv settings put global binder_calls_stats 'latency_observer_sharding_modulo=100' >/dev/null 2>&1
tv settings put global ble_scan_balanced_interval_ms '730' >/dev/null 2>&1
tv settings put global ble_scan_balanced_window_ms '183' >/dev/null 2>&1
tv settings put global ble_scan_low_power_interval_ms '10240' >/dev/null 2>&1
tv settings put global ble_scan_low_power_window_ms '512' >/dev/null 2>&1
tv settings put global blocking_helper_dismiss_to_view_ratio 'null' >/dev/null 2>&1
tv settings put global blocking_helper_streak_limit 'null' >/dev/null 2>&1
tv settings put global bluetooth_disabled_profiles '0' >/dev/null 2>&1
tv settings put global bluetooth_on '1' >/dev/null 2>&1
tv settings put global bluetooth_sanitized_exposure_notification_supported '1' >/dev/null 2>&1
tv settings put global boot_count '3' >/dev/null 2>&1
tv settings put global call_auto_retry '0' >/dev/null 2>&1
tv settings put global car_dock_sound '/product/media/audio/ui/Dock.ogg' >/dev/null 2>&1
tv settings put global car_undock_sound '/product/media/audio/ui/Undock.ogg' >/dev/null 2>&1
tv settings put global cdma_cell_broadcast_sms '1' >/dev/null 2>&1
tv settings put global cert_pin_content_url 'https://www.gstatic.com/android/config_update/08202014-pins.txt' >/dev/null 2>&1
tv settings put global cert_pin_metadata_url 'https://www.gstatic.com/android/config_update/08202014-metadata.txt' >/dev/null 2>&1
tv settings put global charging_started_sound '/product/media/audio/ui/ChargingStarted.ogg' >/dev/null 2>&1
tv settings put global content_capture_service_explicitly_enabled 'default' >/dev/null 2>&1
tv settings put global data_roaming '0' >/dev/null 2>&1
tv settings put global database_creation_buildid 'STT2.230203.001' >/dev/null 2>&1
tv settings put global debug_app 'null' >/dev/null 2>&1
tv settings put global default_install_location '0' >/dev/null 2>&1
tv settings put global default_restrict_background_data '0' >/dev/null 2>&1
tv settings put global desk_dock_sound '/product/media/audio/ui/Dock.ogg' >/dev/null 2>&1
tv settings put global desk_undock_sound '/product/media/audio/ui/Undock.ogg' >/dev/null 2>&1
tv settings put global development_settings_enabled '1' >/dev/null 2>&1
tv settings put global device_name 'GoogleTV5869' >/dev/null 2>&1
tv settings put global device_provisioned '1' >/dev/null 2>&1
tv settings put global dock_audio_media_enabled '1' >/dev/null 2>&1
tv settings put global dock_sounds_enabled '0' >/dev/null 2>&1
tv settings put global dock_sounds_enabled_when_accessbility '0' >/dev/null 2>&1
tv settings put global dolby_audio_processing_enable '1' >/dev/null 2>&1
tv settings put global dropbox:storage_trim 'disabled' >/dev/null 2>&1
tv settings put global dropbox:system_app_wtf 'disabled' >/dev/null 2>&1
tv settings put global dropbox:system_server_wtf 'disabled' >/dev/null 2>&1
tv settings put global emergency_call_codes_data 'null' >/dev/null 2>&1
tv settings put global emergency_tone '0' >/dev/null 2>&1
tv settings put global enable_non_resizable_multi_window '0' >/dev/null 2>&1
tv settings put global gnss_satellite_blocklist '' >/dev/null 2>&1
tv settings put global hdmi_control_auto_device_off_enabled '1' >/dev/null 2>&1
tv settings put global hdmi_control_auto_wakeup_enabled '0' >/dev/null 2>&1
tv settings put global hdmi_control_enabled '1' >/dev/null 2>&1
tv settings put global hdmi_control_volume_control_enabled '1' >/dev/null 2>&1
tv settings put global hdmi_earc_connected '1' >/dev/null 2>&1
tv settings put global hdmi_earc_control_enabled '2' >/dev/null 2>&1
tv settings put global hdmi_system_audio_control_enabled '1' >/dev/null 2>&1
tv settings put global heads_up_notifications_enabled '1' >/dev/null 2>&1
tv settings put global hybrid_sysui_battery_warning_flags '' >/dev/null 2>&1
tv settings put global job_scheduler_constants '' >/dev/null 2>&1
tv settings put global job_scheduler_quota_controller_constants 'max_job_count_per_rate_limiting_window=10,rate_limiting_window_ms=60000,max_job_count_active=75,max_session_count_active=75' >/dev/null 2>&1
tv settings put global job_scheduler_time_controller_constants '' >/dev/null 2>&1
tv settings put global last_deviceselect_physicaladdress '0' >/dev/null 2>&1
tv settings put global lid_behavior '0' >/dev/null 2>&1
tv settings put global location_background_throttle_interval_ms '0' >/dev/null 2>&1
tv settings put global location_ignore_settings_package_whitelist 'com.google.android.gms,com.google.android.dialer' >/dev/null 2>&1
tv settings put global lock_sound '/product/media/audio/ui/Lock.ogg' >/dev/null 2>&1
tv settings put global low_battery_sound '/product/media/audio/ui/LowBattery.ogg' >/dev/null 2>&1
tv settings put global low_battery_sound_timeout '0' >/dev/null 2>&1
tv settings put global low_power '0' >/dev/null 2>&1
tv settings put global max_sound_trigger_detection_service_ops_per_day '1000' >/dev/null 2>&1
tv settings put global mobile_data '1' >/dev/null 2>&1
tv settings put global mobile_data_always_on '1' >/dev/null 2>&1
tv settings put global mode_ringer '2' >/dev/null 2>&1
tv settings put global multi_cb '0' >/dev/null 2>&1
tv settings put global multi_device_onchange_amplifier '0' >/dev/null 2>&1
tv settings put global netstats_enabled '0' >/dev/null 2>&1
tv settings put global network_recommendations_enabled '0' >/dev/null 2>&1
tv settings put global network_scoring_ui_enabled '1' >/dev/null 2>&1
tv settings put global network_watchlist_enabled '' >/dev/null 2>&1
tv settings put global network_watchlist_last_report_time '1794726000000' >/dev/null 2>&1
tv settings put global night_display_forced_auto_mode_available '0' >/dev/null 2>&1
tv settings put global notification_snooze_options 'null' >/dev/null 2>&1
tv settings put global nrdp_audio_platform_capabilities '{"audiocaps":{"continuousAudio":true,"aaudio":true,"aacLatencyCompensation":0,"uiAudioBufferDelayOffset":30,"pcm":{"mixing":true,"transition":"ease","bufSize":8192},"ddplus":{"enabled":true,"mixing":true,"transition":"ease","bufSize":13824},"atmos":{"enabled":true,"mixing":true,"transition":"ease","bufSize":21504,"virtualization":true}}}' >/dev/null 2>&1
tv settings put global nrdp_external_surround_sound_enabled '1' >/dev/null 2>&1
tv settings put global nrdp_platform_capabilities '{"hdrOutputType":"notApplicable","formatNotificationType":"suppressible", "minVideoFramesForPlaybackStart":"46","aacLatencyCompensation":"0"}' >/dev/null 2>&1
tv settings put global package_verifier_user_consent '1' >/dev/null 2>&1
tv settings put global persist.app.bi.aid 'AFC06F17B7B7A92430FC318585E4A5EA3D397B3B3ACE3B4F96EE30DCB2AFB602' >/dev/null 2>&1
tv settings put global phenotype_test_setting 'V15AboveDefault' >/dev/null 2>&1
tv settings put global power_button_long_press '1' >/dev/null 2>&1
tv settings put global power_sounds_enabled '1' >/dev/null 2>&1
tv settings put global preferred_network_mode '' >/dev/null 2>&1
tv settings put global send_action_app_error '1' >/dev/null 2>&1
tv settings put global set_install_location '0' >/dev/null 2>&1
tv settings put global settings_client_type 'TCL-NA-RT2875-P01' >/dev/null 2>&1
tv settings put global settings_use_external_provider_api '1' >/dev/null 2>&1
tv settings put global settings_use_psd_api '1' >/dev/null 2>&1
tv settings put global show_airplay_setting_ui '1' >/dev/null 2>&1
tv settings put global smart_replies_in_notifications_flags 'enabled=true,max_squeeze_remeasure_attempts=3,requires_targeting_p=true' >/dev/null 2>&1
tv settings put global sms_short_codes_content_url 'https://www.gstatic.com/android/config_update/09252026-sms-denylist.txt' >/dev/null 2>&1
tv settings put global sms_short_codes_metadata_url 'https://www.gstatic.com/android/config_update/09252026-sms-denylist-metadata.txt' >/dev/null 2>&1
tv settings put global soft_ap_timeout_enabled '0' >/dev/null 2>&1
tv settings put global sound_effects_type '0' >/dev/null 2>&1
tv settings put global sound_trigger_detection_service_op_timeout '15000' >/dev/null 2>&1
tv settings put global sqlite_compatibility_wal_flags '' >/dev/null 2>&1
tv settings put global stay_on_while_plugged_in '0' >/dev/null 2>&1
tv settings put global subscription_mode '0' >/dev/null 2>&1
tv settings put global sys_storage_full_threshold_bytes '314572800' >/dev/null 2>&1
tv settings put global sys_storage_threshold_max_bytes '524288000' >/dev/null 2>&1
tv settings put global sys_uidcpupower '' >/dev/null 2>&1
tv settings put global sysui_demo_allowed '0' >/dev/null 2>&1
tv settings put global sysui_tuner_demo_on '0' >/dev/null 2>&1
tv settings put global tcl_app_esticker_support_update '1' >/dev/null 2>&1
tv settings put global tcl_app_esticker_video_carousel 'true' >/dev/null 2>&1
tv settings put global tcl_app_quick_settings_first_launch '0' >/dev/null 2>&1
tv settings put global tcl_app_settings_ai_sonic 'false' >/dev/null 2>&1
tv settings put global tcl_app_settings_boot_count '3' >/dev/null 2>&1
tv settings put global tcl_app_settings_control_resident '0' >/dev/null 2>&1
tv settings put global tcl_app_settings_engineer_machine 'true' >/dev/null 2>&1
tv settings put global tcl_app_settings_output_bluetooth_speaker 'false' >/dev/null 2>&1
tv settings put global tcl_app_settings_output_subwoofer_spdif 'true' >/dev/null 2>&1
tv settings put global tcl_app_settings_picture_effects_for_art_tv 'false' >/dev/null 2>&1
tv settings put global tcl_app_ssm_cidclient_start '0' >/dev/null 2>&1
tv settings put global tcl_app_ssm_switch '1' >/dev/null 2>&1
tv settings put global tcl_app_update_peripheral_is_upgrading_z100 '0' >/dev/null 2>&1
tv settings put global tcl_device_out_type '1' >/dev/null 2>&1
tv settings put global tcl_diagnostic_status '0' >/dev/null 2>&1
tv settings put global tcl_in_tv_when_last_standby '0' >/dev/null 2>&1
tv settings put global tcl_sys_auto_standby_emergency_mode '' >/dev/null 2>&1
tv settings put global tcl_sys_input_key_intercept '' >/dev/null 2>&1
tv settings put global tcl_sys_settings_provider_version '2.0008' >/dev/null 2>&1
tv settings put global tcl_sys_storage_extreme_low 'false' >/dev/null 2>&1
tv settings put global tcl_sys_storage_extreme_low_threshold_bytes '104857600' >/dev/null 2>&1
tv settings put global tcl_sys_time_status '1' >/dev/null 2>&1
tv settings put global tcl_systemui_bo_dialog_remind '0' >/dev/null 2>&1
tv settings put global tcl_uxp_status '0' >/dev/null 2>&1
tv settings put global text_classifier_constants 'null' >/dev/null 2>&1
tv settings put global theater_mode_on '0' >/dev/null 2>&1
tv settings put global time_remaining_estimate_based_on_usage '0' >/dev/null 2>&1
tv settings put global time_remaining_estimate_millis '-1' >/dev/null 2>&1
tv settings put global transition_animation_scale '1.0' >/dev/null 2>&1
tv settings put global trusted_sound '/product/media/audio/ui/Trusted.ogg' >/dev/null 2>&1
tv settings put global unlock_sound '/product/media/audio/ui/Unlock.ogg' >/dev/null 2>&1
tv settings put global update_peripheral_upgrading '0' >/dev/null 2>&1
tv settings put global usb_mass_storage_enabled '1' >/dev/null 2>&1
tv settings put global userAgreementButtonAgree '1' >/dev/null 2>&1
tv settings put global user_disabled_hdr_formats '' >/dev/null 2>&1
tv settings put global verifier_timeout '17000' >/dev/null 2>&1
tv settings put global wait_for_debugger '0' >/dev/null 2>&1
tv settings put global wifi_display_on '0' >/dev/null 2>&1
tv settings put global wifi_max_dhcp_retry_count '0' >/dev/null 2>&1
tv settings put global wifi_migration_completed '1' >/dev/null 2>&1
tv settings put global wifi_networks_available_notification_on '1' >/dev/null 2>&1
tv settings put global wifi_on '1' >/dev/null 2>&1
tv settings put global wifi_scan_always_enabled '1' >/dev/null 2>&1
tv settings put global wifi_sleep_policy '2' >/dev/null 2>&1
tv settings put global wifi_wakeup_enabled '0' >/dev/null 2>&1
tv settings put global window_animation_scale '1.0' >/dev/null 2>&1
tv settings put global wireless_charging_started_sound '/product/media/audio/ui/WirelessChargingStarted.ogg' >/dev/null 2>&1
tv settings put global zen_duration 'null' >/dev/null 2>&1
tv settings put global zen_mode '0' >/dev/null 2>&1
tv settings put global zen_mode_config_etag '1249128678' >/dev/null 2>&1
tv settings put global zram_enabled '1' >/dev/null 2>&1

echo ">> Resetting default launcher to stock Google TV LauncherX"
tv cmd package set-home-activity com.google.android.apps.tv.launcherx/.home.VanillaModeHomeActivity >/dev/null 2>&1

echo ">> Done. A reboot is recommended:"
echo "     adb -s $SERIAL reboot"
