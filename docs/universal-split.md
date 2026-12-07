# Universal audio-only branch
Owner requested separate add-ons: retain player volume, modifier-wheel/HUD, distance curves and SPR support here; move world-dependent automute into a separate client mod. No server/world profiles, Xaero dependency, voice interception or policy gate in the universal runtime. Old profile files are left untouched on disk and ignored. Existing QA records and probes predate the split and are not current verification; update the relevant GUI/volume probes before release. A separate mod must have its own ID/config and no dependency on this mod.

## Local verification
- Java 25: 144 core/volume/distance assertions.
- OpenAL loopback: 1212 distance assertions and 152 EFX assertions passed; PipeWire event-context warnings did not prevent loopback completion.
- Offline compile against 111 exact launcher dependencies succeeded.
- alpha.6+local SHA256 b311709ba76ceadbd59cfbf659a58c7e5f7ab1726432f6015816cf2490145db8.
- Archive: 28 entries, three registered mixins, 24 matching RU/EN keys, no profile/backend/Xaero/gate classes. No upstream binaries.
- No connected client launch, physical UI acceptance, hosted CI, installation or release. Historical QA fixtures must not be used as current acceptance.
