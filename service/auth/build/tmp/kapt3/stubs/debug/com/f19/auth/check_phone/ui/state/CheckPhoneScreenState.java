package com.f19.auth.check_phone.ui.state;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010 \n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u001c\n\u0002\u0010\b\n\u0002\b\u0002\b\u0087\b\u0018\u00002\u00020\u0001By\u0012\b\b\u0002\u0010\u0002\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007\u0012\b\b\u0002\u0010\b\u001a\u00020\u0007\u0012\b\b\u0002\u0010\t\u001a\u00020\u0003\u0012\u000e\b\u0002\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u00050\u000b\u0012\u000e\b\u0002\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u00050\u000b\u0012\b\b\u0002\u0010\r\u001a\u00020\u0007\u0012\n\b\u0002\u0010\u000e\u001a\u0004\u0018\u00010\u0003\u0012\n\b\u0002\u0010\u000f\u001a\u0004\u0018\u00010\u0010\u00a2\u0006\u0002\u0010\u0011J\t\u0010\u001f\u001a\u00020\u0003H\u00c6\u0003J\u000b\u0010 \u001a\u0004\u0018\u00010\u0010H\u00c6\u0003J\t\u0010!\u001a\u00020\u0005H\u00c6\u0003J\t\u0010\"\u001a\u00020\u0007H\u00c6\u0003J\t\u0010#\u001a\u00020\u0007H\u00c6\u0003J\t\u0010$\u001a\u00020\u0003H\u00c6\u0003J\u000f\u0010%\u001a\b\u0012\u0004\u0012\u00020\u00050\u000bH\u00c6\u0003J\u000f\u0010&\u001a\b\u0012\u0004\u0012\u00020\u00050\u000bH\u00c6\u0003J\t\u0010\'\u001a\u00020\u0007H\u00c6\u0003J\u000b\u0010(\u001a\u0004\u0018\u00010\u0003H\u00c6\u0003J}\u0010)\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00072\b\b\u0002\u0010\b\u001a\u00020\u00072\b\b\u0002\u0010\t\u001a\u00020\u00032\u000e\b\u0002\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u00050\u000b2\u000e\b\u0002\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u00050\u000b2\b\b\u0002\u0010\r\u001a\u00020\u00072\n\b\u0002\u0010\u000e\u001a\u0004\u0018\u00010\u00032\n\b\u0002\u0010\u000f\u001a\u0004\u0018\u00010\u0010H\u00c6\u0001J\u0013\u0010*\u001a\u00020\u00072\b\u0010+\u001a\u0004\u0018\u00010\u0001H\u00d6\u0003J\t\u0010,\u001a\u00020-H\u00d6\u0001J\t\u0010.\u001a\u00020\u0003H\u00d6\u0001R\u0013\u0010\u000f\u001a\u0004\u0018\u00010\u0010\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0013R\u0017\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u00050\u000b\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015R\u0017\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u00050\u000b\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0015R\u0011\u0010\t\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0018R\u0013\u0010\u000e\u001a\u0004\u0018\u00010\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u0018R\u0011\u0010\u0006\u001a\u00020\u0007\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0006\u0010\u001aR\u0011\u0010\r\u001a\u00020\u0007\u00a2\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u001aR\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u0018R\u0011\u0010\u0004\u001a\u00020\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u001dR\u0011\u0010\b\u001a\u00020\u0007\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001e\u0010\u001a\u00a8\u0006/"}, d2 = {"Lcom/f19/auth/check_phone/ui/state/CheckPhoneScreenState;", "", "phoneNumber", "", "selectedCountryData", "Lcom/f19/auth/check_phone/ui/view/CountryData;", "isContinueEnabled", "", "showCountrySheet", "countrySearchQuery", "countries", "", "countriesSearch", "isLoading", "error", "checkPhoneData", "Lcom/f19/model/response/CheckPhoneData;", "(Ljava/lang/String;Lcom/f19/auth/check_phone/ui/view/CountryData;ZZLjava/lang/String;Ljava/util/List;Ljava/util/List;ZLjava/lang/String;Lcom/f19/model/response/CheckPhoneData;)V", "getCheckPhoneData", "()Lcom/f19/model/response/CheckPhoneData;", "getCountries", "()Ljava/util/List;", "getCountriesSearch", "getCountrySearchQuery", "()Ljava/lang/String;", "getError", "()Z", "getPhoneNumber", "getSelectedCountryData", "()Lcom/f19/auth/check_phone/ui/view/CountryData;", "getShowCountrySheet", "component1", "component10", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "copy", "equals", "other", "hashCode", "", "toString", "auth_debug"})
public final class CheckPhoneScreenState {
    @org.jetbrains.annotations.NotNull()
    private final java.lang.String phoneNumber = null;
    @org.jetbrains.annotations.NotNull()
    private final com.f19.auth.check_phone.ui.view.CountryData selectedCountryData = null;
    private final boolean isContinueEnabled = false;
    private final boolean showCountrySheet = false;
    @org.jetbrains.annotations.NotNull()
    private final java.lang.String countrySearchQuery = null;
    @org.jetbrains.annotations.NotNull()
    private final java.util.List<com.f19.auth.check_phone.ui.view.CountryData> countries = null;
    @org.jetbrains.annotations.NotNull()
    private final java.util.List<com.f19.auth.check_phone.ui.view.CountryData> countriesSearch = null;
    private final boolean isLoading = false;
    @org.jetbrains.annotations.Nullable()
    private final java.lang.String error = null;
    @org.jetbrains.annotations.Nullable()
    private final com.f19.model.response.CheckPhoneData checkPhoneData = null;
    
    public CheckPhoneScreenState(@org.jetbrains.annotations.NotNull()
    java.lang.String phoneNumber, @org.jetbrains.annotations.NotNull()
    com.f19.auth.check_phone.ui.view.CountryData selectedCountryData, boolean isContinueEnabled, boolean showCountrySheet, @org.jetbrains.annotations.NotNull()
    java.lang.String countrySearchQuery, @org.jetbrains.annotations.NotNull()
    java.util.List<com.f19.auth.check_phone.ui.view.CountryData> countries, @org.jetbrains.annotations.NotNull()
    java.util.List<com.f19.auth.check_phone.ui.view.CountryData> countriesSearch, boolean isLoading, @org.jetbrains.annotations.Nullable()
    java.lang.String error, @org.jetbrains.annotations.Nullable()
    com.f19.model.response.CheckPhoneData checkPhoneData) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getPhoneNumber() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.f19.auth.check_phone.ui.view.CountryData getSelectedCountryData() {
        return null;
    }
    
    public final boolean isContinueEnabled() {
        return false;
    }
    
    public final boolean getShowCountrySheet() {
        return false;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getCountrySearchQuery() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<com.f19.auth.check_phone.ui.view.CountryData> getCountries() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<com.f19.auth.check_phone.ui.view.CountryData> getCountriesSearch() {
        return null;
    }
    
    public final boolean isLoading() {
        return false;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.String getError() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final com.f19.model.response.CheckPhoneData getCheckPhoneData() {
        return null;
    }
    
    public CheckPhoneScreenState() {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String component1() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final com.f19.model.response.CheckPhoneData component10() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.f19.auth.check_phone.ui.view.CountryData component2() {
        return null;
    }
    
    public final boolean component3() {
        return false;
    }
    
    public final boolean component4() {
        return false;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String component5() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<com.f19.auth.check_phone.ui.view.CountryData> component6() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<com.f19.auth.check_phone.ui.view.CountryData> component7() {
        return null;
    }
    
    public final boolean component8() {
        return false;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.String component9() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.f19.auth.check_phone.ui.state.CheckPhoneScreenState copy(@org.jetbrains.annotations.NotNull()
    java.lang.String phoneNumber, @org.jetbrains.annotations.NotNull()
    com.f19.auth.check_phone.ui.view.CountryData selectedCountryData, boolean isContinueEnabled, boolean showCountrySheet, @org.jetbrains.annotations.NotNull()
    java.lang.String countrySearchQuery, @org.jetbrains.annotations.NotNull()
    java.util.List<com.f19.auth.check_phone.ui.view.CountryData> countries, @org.jetbrains.annotations.NotNull()
    java.util.List<com.f19.auth.check_phone.ui.view.CountryData> countriesSearch, boolean isLoading, @org.jetbrains.annotations.Nullable()
    java.lang.String error, @org.jetbrains.annotations.Nullable()
    com.f19.model.response.CheckPhoneData checkPhoneData) {
        return null;
    }
    
    @java.lang.Override()
    public boolean equals(@org.jetbrains.annotations.Nullable()
    java.lang.Object other) {
        return false;
    }
    
    @java.lang.Override()
    public int hashCode() {
        return 0;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public java.lang.String toString() {
        return null;
    }
}