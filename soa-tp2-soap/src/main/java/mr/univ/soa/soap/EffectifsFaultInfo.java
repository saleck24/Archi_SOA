package mr.univ.soa.soap;

import jakarta.xml.bind.annotation.XmlType;

@XmlType(name = "EffectifsFaultInfo",
         namespace = "urn:universite:effectifs")
public class EffectifsFaultInfo {
    private String code;

    public EffectifsFaultInfo() {}

    public EffectifsFaultInfo(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
